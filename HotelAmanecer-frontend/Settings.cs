namespace HotelAmanecer;

/// <summary>
/// Configuración centralizada de la aplicación.
/// La URL del backend JHipster está en appsettings.json → "Api:BaseUrl" (puerto 9999).
/// </summary>
public static class Settings
{
    /// <summary>
    /// Duración máxima de una sesión, expresada en segundos.
    /// 300 segundos = 5 minutos.
    /// </summary>
    public const int SessionTimeoutSeconds = 300;
}
