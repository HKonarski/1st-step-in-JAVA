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

## Porta dinamica

O servidor aceita a porta nesta ordem:

1. argumento do programa;
2. variavel de ambiente `PORT`;
3. variavel de ambiente `WEBSITES_PORT`;
4. porta `8080`.

Exemplo no Windows:

```powershell
$env:PORT="9090"
.\run-web.ps1
```

## Autenticacao basica

As operacoes de criacao, edicao e exclusao exigem autenticacao HTTP Basic.
Configure:

```powershell
$env:ADMIN_USER="admin"
$env:ADMIN_PASSWORD="senha-forte"
```

Sem configuracao, o usuario local sera `admin` e a senha `change-me`.

## Deploy no Azure App Service

O workflow `.github/workflows/deploy-app-service.yml` cria o JAR executavel
e publica em `tradelistpkm`, dentro do resource group `trade-list`.

Configure estes secrets em **GitHub > Settings > Secrets and variables >
Actions**:

- `AZURE_CREDENTIALS`: credenciais de um service principal com acesso ao App
  Service.
- `PG_URL` nao e necessario no deploy: o workflow cria o PostgreSQL e gera a
  URL JDBC automaticamente.
- `PG_USER`: usuario do PostgreSQL.
- `PG_PASSWORD`: senha do PostgreSQL.
- `ADMIN_USER`: usuario administrativo das operacoes de cadastro e exclusao.
- `ADMIN_PASSWORD`: senha administrativa das operacoes de cadastro e exclusao.
- `ADMIN_USER`: usuario administrativo da interface.
- `ADMIN_PASSWORD`: senha administrativa da interface.
