BARBERSHOP - SISTEMA DE GERENCIAMENTO DE BARBEARIA

REQUISITOS

- Java JDK 17 ou superior
- MySQL Server 8.0 ou superior
- IntelliJ IDEA

BIBLIOTECAS

- mysql-connector-j-9.5.0.jar
- jfreechart-1.0.19.jar
- jcommon-1.0.23.jar
- itextpdf-5.5.13.3.jar

CONFIGURAÇÃO

1. Instale o MySQL Server.

2. Crie o usuário do banco:

   Usuário: barbershop
   Senha: 1234

3. Execute o script:

   database/banco_barbershop.sql

4. Verifique as configurações da conexão em:

   br.com.barbershop.dao.Conexao

5. Abra o projeto no IntelliJ IDEA.

6. Adicione as bibliotecas da pasta lib ao projeto.

7. Execute a classe:

   Main.java

LOGIN PADRÃO

Usuário: admin
Senha: 123

ESTRUTURA DO PROJETO

src/
├── controller
├── dao
├── model
├── util
└── view

database/
└── banco_barbershop.sql

AUTOR

Artur Teixeira da Silva