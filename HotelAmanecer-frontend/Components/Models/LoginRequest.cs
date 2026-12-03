namespace HotelAmanecer.Components.Models;

/// <summary>Cuerpo que espera JHipster en POST /api/authenticate.</summary>
public class LoginRequest
{
    public string username { get; set; } = string.Empty;
    public string password { get; set; } = string.Empty;
    public bool rememberMe { get; set; }
}
