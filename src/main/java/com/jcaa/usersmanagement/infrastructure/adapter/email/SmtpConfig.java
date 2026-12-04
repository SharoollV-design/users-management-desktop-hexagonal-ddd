package com.jcaa.usersmanagement.infrastructure.adapter.email;

public record SmtpConfig(
  String host, int port, String username, String password, String fromAddress, String fromName) {

  public static SmtpConfig fromEnv() {
    String host = leer("SMTP_HOST");
    String portStr = leer("SMTP_PORT");
    String username = leer("SMTP_USERNAME");
    String password = leer("SMTP_PASSWORD");
    String fromAddress = leer("SMTP_FROM_ADDRESS");
    String fromName = leer("SMTP_FROM_NAME");

    if (host == null
        || host.isBlank()
        || portStr == null
        || portStr.isBlank()
        || username == null
        || username.isBlank()
        || password == null
        || password.isBlank()
        || fromAddress == null
        || fromAddress.isBlank()) {
      return null;
    }

    int port = Integer.parseInt(portStr.trim());
    String resolvedFromName =
        (fromName == null || fromName.isBlank()) ? "Sistema CEA" : fromName.trim();

    return new SmtpConfig(
        host.trim(), port, username.trim(), password, fromAddress.trim(), resolvedFromName);
  }

  private static String leer(final String clave) {
    String prop = System.getProperty(clave);
    return (prop != null && !prop.isBlank()) ? prop : System.getenv(clave);
  }
}
