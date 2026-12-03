namespace HotelAmanecer.Components.Security;

/// <summary>
/// Perfiles (authorities) definidos en JHipster.
/// Deben coincidir con authority.csv y AuthoritiesConstants.java del backend.
/// </summary>
public static class Roles
{
    public const string Admin = "ROLE_ADMIN";
    public const string Recepcionista = "ROLE_RECEPCIONISTA";
    public const string Cliente = "ROLE_CLIENTE";
    public const string User = "ROLE_USER";

    /// <summary>Nombre legible del perfil principal de un usuario.</summary>
    public static string NombrePerfil(IEnumerable<string> roles)
    {
        var lista = roles.ToList();
        if (lista.Contains(Admin)) return "Administrador";
        if (lista.Contains(Recepcionista)) return "Recepcionista";
        if (lista.Contains(Cliente)) return "Cliente";
        return "Usuario";
    }
}
