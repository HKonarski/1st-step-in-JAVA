# PostgreSQL - listaPkm

## Banco

Crie o banco no PostgreSQL:

```sql
CREATE DATABASE pokemon_go;
```

O aplicativo cria automaticamente as tabelas `players` e `pokemon_trades`.

## Configuracao

No Windows PowerShell:

```powershell
$env:PG_URL="jdbc:postgresql://localhost:5432/pokemon_go"
$env:PG_USER="postgres"
$env:PG_PASSWORD="sua_senha"
```

## Executar com Maven

```powershell
mvn compile
mvn exec:java
```

As variaveis `PG_URL`, `PG_USER` e `PG_PASSWORD` sao opcionais. Os valores padrao sao:

- URL: `jdbc:postgresql://localhost:5432/pokemon_go`
- Usuario: `postgres`
- Senha: vazia

## Interface web

Inicie o servidor web:

```powershell
mvn compile
mvn exec:java
```

Depois abra no navegador:

```text
http://localhost:8080
```

A interface permite cadastrar jogadores, cadastrar Pokemon, listar
jogadores e consultar por nickname.

## Executar sem Maven

No Windows, execute o script:

```powershell
.\run-web.ps1
```

O servidor permanece disponivel em `http://localhost:8080`. Quando o
PostgreSQL nao estiver iniciado, a pagina abre normalmente e a API informa
que o banco esta indisponivel.
