using System.Net.Http.Json;
using System.Text;
using System.Text.Json;
using HotelAmanecer.Components.Models;

namespace HotelAmanecer.Components.Services;

/// <summary>
/// Inicia sesión contra JHipster (POST /api/authenticate) y guarda el token JWT.
/// Del token se leen el usuario (claim "sub") y sus perfiles (claim "auth").
/// </summary>
public class AuthService
{
    private readonly HttpClient _http;
    private readonly string _baseUrl;

    public string? Token { get; private set; }
    public string? Username { get; private set; }
    public IReadOnlyList<string> Roles { get; private set; } = Array.Empty<string>();

    /// <summary>Nombre para mostrar (nombres y apellidos de jhi_user). Si no hay, el usuario de login.</summary>
    public string? NombreMostrar { get; private set; }

    public AuthService(HttpClient http, IConfiguration configuration)
    {
        _http = http;
        _baseUrl = (configuration["Api:BaseUrl"] ?? "http://localhost:9999").TrimEnd('/');
    }

    /// <summary>Motivo del último intento fallido, listo para mostrar en el login.</summary>
    public string? UltimoError { get; private set; }

    public const string ErrorCredenciales = "No se pudo iniciar sesión. Verifica tus credenciales o contraseña.";

    public async Task<string?> Login(string user, string pass)
    {
        Logout();
        UltimoError = null;

        var login = new LoginRequest
        {
            username = user,
            password = pass,
            rememberMe = false
        };

        try
        {
            var response = await _http.PostAsJsonAsync($"{_baseUrl}/api/authenticate", login);

            if (!response.IsSuccessStatusCode)
            {
                UltimoError = (int)response.StatusCode is 401 or 400 or 403
                    ? ErrorCredenciales
                    : $"El servidor respondió con un error ({(int)response.StatusCode}). Inténtalo nuevamente.";
                return null;
            }

            var result = await response.Content.ReadFromJsonAsync<LoginResponse>();

            if (string.IsNullOrWhiteSpace(result?.id_token))
                return null;

            Token = result.id_token;
            LeerDatosDelToken(Token, user);
            await CargarNombre();

            return Token;
        }
        catch (HttpRequestException)
        {
            UltimoError = $"No se pudo conectar con el servidor ({_baseUrl}). Verifica que el backend JHipster esté iniciado.";
            return null;
        }
    }

    public void Logout()
    {
        Token = null;
        Username = null;
        NombreMostrar = null;
        Roles = Array.Empty<string>();
    }

    /// <summary>GET /api/account de JHipster devuelve firstName y lastName del usuario conectado.</summary>
    private async Task CargarNombre()
    {
        NombreMostrar = Username;
        try
        {
            using var request = new HttpRequestMessage(HttpMethod.Get, $"{_baseUrl}/api/account");
            request.Headers.Authorization = new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", Token);
            using var response = await _http.SendAsync(request);
            if (!response.IsSuccessStatusCode) return;

            using var doc = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
            var nombres = doc.RootElement.TryGetProperty("firstName", out var f) && f.ValueKind == JsonValueKind.String ? f.GetString()?.Trim() : null;
            var apellidos = doc.RootElement.TryGetProperty("lastName", out var l) && l.ValueKind == JsonValueKind.String ? l.GetString()?.Trim() : null;

            // El admin de JHipster tiene "Administrator Administrator": se evita repetir.
            var completo = string.Equals(nombres, apellidos, StringComparison.OrdinalIgnoreCase)
                ? nombres
                : $"{nombres} {apellidos}".Trim();

            if (!string.IsNullOrWhiteSpace(completo))
                NombreMostrar = completo;
        }
        catch (HttpRequestException) { }
        catch (JsonException) { }
    }

    /// <summary>
    /// Decodifica el payload del JWT (sin validar la firma: eso lo hace JHipster en cada petición).
    /// JHipster guarda los perfiles en el claim "auth" separados por espacio en JHipster 9 ("ROLE_ADMIN ROLE_USER") o por coma en versiones anteriores.
    /// </summary>
    private void LeerDatosDelToken(string token, string usuarioIngresado)
    {
        Username = usuarioIngresado;
        Roles = Array.Empty<string>();

        try
        {
            var partes = token.Split('.');
            if (partes.Length < 2) return;

            var payload = partes[1].Replace('-', '+').Replace('_', '/');
            payload = payload.PadRight(payload.Length + (4 - payload.Length % 4) % 4, '=');
            var json = Encoding.UTF8.GetString(Convert.FromBase64String(payload));

            using var doc = JsonDocument.Parse(json);
            var root = doc.RootElement;

            if (root.TryGetProperty("sub", out var sub) && sub.ValueKind == JsonValueKind.String)
                Username = sub.GetString();

            if (root.TryGetProperty("auth", out var auth) && auth.ValueKind == JsonValueKind.String)
            {
                Roles = (auth.GetString() ?? string.Empty)
                    .Split(new[] { ',', ' ' }, StringSplitOptions.RemoveEmptyEntries | StringSplitOptions.TrimEntries)
                    .ToList();
            }
        }
        catch (FormatException) { }
        catch (JsonException) { }
    }
}
