# Kenia Cake's - Sistema de gestão para confeitaria

Sistema web feito para a Kenia Cake's, uma confeitaria artesanal do bairro Santa Cristina, em Santo André - SP, que vende doces, bolos, bolos de pote e cookies por encomenda.

Antes do sistema, os pedidos chegavam pelo WhatsApp e eram anotados no bloco de notas do celular, e a maior dificuldade era saber quanto cobrar por cada produto e quanto realmente sobrava de lucro. O sistema organiza as encomendas e os pagamentos e mostra o custo e o lucro de cada venda.

Projeto desenvolvido na disciplina de Projeto de Software (Experiência Prática), do curso de Análise e Desenvolvimento de Sistemas, ligado ao ODS 8 - Trabalho Decente e Crescimento Econômico.

Site publicado: https://api-connect-rafael-souza.vercel.app

## Funcionalidades

- Login para acessar o sistema
- Dashboard com um resumo das vendas
- Cadastro de clientes, produtos e sabores
- Cadastro de ingredientes com preço e tamanho da embalagem
- Receitas com cálculo do custo por unidade e preço sugerido de venda
- Registro de vendas com desconto, forma de pagamento e status (pendente ou pago)
- Custo de produção guardado na venda para calcular o lucro bruto
- Pagamentos parciais, como o sinal de 50%, mostrando quanto falta receber
- Controle de caixa
- Relatórios de vendas, produto mais vendido e cliente que mais compra

## Estrutura do repositório

```
backend/    API REST em Java com Spring Boot e PostgreSQL
frontend/   telas do sistema em React com Vite
```

## Tecnologias

| Parte | Tecnologias | Hospedagem |
|---|---|---|
| Back end | Java 21, Spring Boot, Spring Data JPA, Maven, PostgreSQL | Render (Docker) |
| Front end | React 19, Vite, React Router, JavaScript, HTML e CSS | Vercel |

O back end segue a divisão em camadas controller, service, repository e model. O front end conversa com ele pela API REST, enviando o token de login em cada chamada.

## Como rodar o projeto

### Back end

É preciso ter o Java 21 e o PostgreSQL instalados, com um banco chamado `confeitaria`.

1. Entrar na pasta `backend`
2. Copiar `src/main/resources/application.properties.example` para `src/main/resources/application.properties` e preencher a senha do banco e o usuário e senha do login
3. Rodar

```
./mvnw spring-boot:run
```

A API sobe em http://localhost:8080. As tabelas são criadas automaticamente pelo Hibernate.

O arquivo `application.properties` não vai para o GitHub porque guarda senhas. Em produção esses valores ficam nas variáveis de ambiente do Render.

### Front end

É preciso ter o Node.js instalado e o back end rodando.

1. Entrar na pasta `frontend`
2. Criar o arquivo `.env` a partir do `.env.example`
3. Instalar as dependências e rodar

```
npm install
npm run dev
```

O sistema abre em http://localhost:5173.

## Autor

Rafael Souza
