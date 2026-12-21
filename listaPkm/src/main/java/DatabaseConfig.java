public class DatabaseConfig
{
    private final String url;
    private final String user;
    private final String password;

    private DatabaseConfig(String url, String user, String password)
    {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig fromEnvironment()
    {
        String url = System.getenv("PG_URL");
        String user = System.getenv("PG_USER");
        String password = System.getenv("PG_PASSWORD");

        if (url == null || url.trim().isEmpty())
        {
            url = "jdbc:postgresql://localhost:5432/pokemon_go";
        }
        if (user == null || user.trim().isEmpty())
        {
            user = "postgres";
        }
        if (password == null)
        {
            password = "";
        }

        return new DatabaseConfig(url, user, password);
    }

    public String getUrl()
    {
        return url;
    }

    public String getUser()
    {
        return user;
    }

    public String getPassword()
    {
        return password;
    }
}
