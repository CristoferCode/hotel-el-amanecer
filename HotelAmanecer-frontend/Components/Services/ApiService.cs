using System.Net;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;
using HotelAmanecer.Components.Models;
using HotelAmanecer.Components.Security;

namespace HotelAmanecer.Components.Services;

/// <summary>Error devuelto por el backend, con un mensaje listo para mostrar.</summary>
public class ApiException : Exception
{
    public HttpStatusCode StatusCode { get; }

    public ApiException(HttpStatusCode statusCode, string message) : base(message)
    {
        StatusCode = statusCode;
    }
}

/// <summary>
/// Cliente genérico para la API REST de JHipster.
/// Agrega automáticamente "Authorization: Bearer {token}" a cada petición.
/// Uso: await Api.GetPageAsync&lt;Habitacion&gt;("api/habitacions", "estado.equals=DISPONIBLE");
/// </summary>
public class ApiService
{
    public static readonly JsonSerializerOptions JsonOptions = new(JsonSerializerDefaults.Web)
    {
        DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull,
        Converters = { new JsonStringEnumConverter() }
    };

    private readonly HttpClient _http;
    private readonly AuthService _auth;
    private readonly JwtAuthenticationStateProvider _authState;
    private readonly string _baseUrl;

    public ApiService(
        HttpClient http,
        AuthService auth,
        JwtAuthenticationStateProvider authState,
        IConfiguration configuration)
    {
        _http = http;
        _auth = auth;
        _authState = authState;
        _baseUrl = (configuration["Api:BaseUrl"] ?? "http://localhost:9999").TrimEnd('/');
    }

    /// <summary>Lista paginada. query usa los filtros de JHipster: "estado.equals=ACTIVA&amp;codigoReserva.contains=RES".</summary>
    public async Task<PaginaResultado<T>> GetPageAsync<T>(string path, string? query = null, int page = 0, int size = 20, string sort = "id,desc")
    {
        var url = $"{path}?page={page}&size={size}&sort={sort}";
        if (!string.IsNullOrWhiteSpace(query))
            url += "&" + query;

        using var response = await SendAsync(HttpMethod.Get, url);
        var items = await response.Content.ReadFromJsonAsync<List<T>>(JsonOptions) ?? new List<T>();

        long total = items.Count;
        if (response.Headers.TryGetValues("X-Total-Count", out var values) &&
            long.TryParse(values.FirstOrDefault(), out var parsed))
        {
            total = parsed;
        }

        return new PaginaResultado<T> { Items = items, Total = total };
    }

    public async Task<T?> GetAsync<T>(string path)
    {
        using var response = await SendAsync(HttpMethod.Get, path);
        return await response.Content.ReadFromJsonAsync<T>(JsonOptions);
    }

    public async Task<T?> PostAsync<T>(string path, T body)
    {
        using var response = await SendAsync(HttpMethod.Post, path, body);
        return await response.Content.ReadFromJsonAsync<T>(JsonOptions);
    }

    public async Task<T?> PutAsync<T>(string path, T body)
    {
        using var response = await SendAsync(HttpMethod.Put, path, body);
        return await response.Content.ReadFromJsonAsync<T>(JsonOptions);
    }

    public async Task DeleteAsync(string path)
    {
        using var response = await SendAsync(HttpMethod.Delete, path);
    }

    /// <summary>POST con un cuerpo de cualquier tipo (o sin cuerpo) y respuesta de otro tipo.</summary>
    public async Task<TRes?> PostJsonAsync<TRes>(string path, object? body = null)
    {
        using var response = await SendAsync(HttpMethod.Post, path, body);
        if (response.Content.Headers.ContentLength == 0)
            return default;
        return await response.Content.ReadFromJsonAsync<TRes>(JsonOptions);
    }

    /// <summary>PUT con un cuerpo de cualquier tipo y respuesta de otro tipo.</summary>
    public async Task<TRes?> PutJsonAsync<TRes>(string path, object body)
    {
        using var response = await SendAsync(HttpMethod.Put, path, body);
        if (response.Content.Headers.ContentLength == 0)
            return default;
        return await response.Content.ReadFromJsonAsync<TRes>(JsonOptions);
    }

    /// <summary>Descarga un archivo (PDF del comprobante, PNG del QR).</summary>
    public async Task<byte[]> GetBytesAsync(string path)
    {
        using var response = await SendAsync(HttpMethod.Get, path);
        return await response.Content.ReadAsByteArrayAsync();
    }

    private async Task<HttpResponseMessage> SendAsync(HttpMethod method, string path, object? body = null)
    {
        var request = new HttpRequestMessage(method, $"{_baseUrl}/{path.TrimStart('/')}");

        if (!string.IsNullOrWhiteSpace(_auth.Token))
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", _auth.Token);

        if (body is not null)
            request.Content = JsonContent.Create(body, body.GetType(), options: JsonOptions);

        HttpResponseMessage response;
        try
        {
            response = await _http.SendAsync(request);
        }
        catch (HttpRequestException)
        {
            throw new ApiException(HttpStatusCode.ServiceUnavailable,
                $"No se pudo conectar con el servidor ({_baseUrl}). Verifica que JHipster esté iniciado.");
        }

        if (response.IsSuccessStatusCode)
        {
            // Cada llamada exitosa cuenta como actividad: reinicia el tiempo de inactividad.
            _authState.RegistrarActividad();
            return response;
        }

        var status = response.StatusCode;
        var detalle = await LeerMensajeDeError(response);
        response.Dispose();

        if (status == HttpStatusCode.Unauthorized)
        {
            _authState.ExpireSession();
            throw new ApiException(status, "Tu sesión no es válida. Ingresa nuevamente.");
        }

        // Las reglas del negocio (ej. "La habitación ya no está disponible") llegan en "detail".
        var mensaje = status switch
        {
            HttpStatusCode.Forbidden => string.IsNullOrEmpty(detalle) || detalle == "Forbidden" ? "No tienes permiso para realizar esta acción." : detalle,
            HttpStatusCode.NotFound => string.IsNullOrEmpty(detalle) || detalle == "Not Found" ? "El registro no existe." : detalle,
            HttpStatusCode.BadRequest => string.IsNullOrEmpty(detalle) || detalle == "Bad Request" ? "Datos inválidos." : detalle,
            _ => $"Error del servidor ({(int)status}). {detalle}"
        };

        throw new ApiException(status, mensaje.Trim());
    }

    /// <summary>JHipster responde errores como ProblemDetails: { "title", "detail", "fieldErrors" }.</summary>
    private static async Task<string> LeerMensajeDeError(HttpResponseMessage response)
    {
        try
        {
            var texto = await response.Content.ReadAsStringAsync();
            if (string.IsNullOrWhiteSpace(texto)) return string.Empty;

            using var doc = JsonDocument.Parse(texto);
            var root = doc.RootElement;

            if (root.TryGetProperty("fieldErrors", out var fieldErrors) && fieldErrors.ValueKind == JsonValueKind.Array)
            {
                var campos = fieldErrors.EnumerateArray()
                    .Select(e => e.TryGetProperty("field", out var f) ? f.GetString() : null)
                    .Where(f => !string.IsNullOrEmpty(f));
                return "Revisa: " + string.Join(", ", campos);
            }

            if (root.TryGetProperty("detail", out var detail) && detail.ValueKind == JsonValueKind.String)
                return detail.GetString() ?? string.Empty;

            if (root.TryGetProperty("title", out var title) && title.ValueKind == JsonValueKind.String)
                return title.GetString() ?? string.Empty;
        }
        catch (JsonException) { }

        return string.Empty;
    }
}
