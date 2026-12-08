# Kenia Cake's - Sistema de gestão para confeitaria (Front end)

Sistema web feito para a Kenia Cake's, uma confeitaria artesanal do bairro Santa Cristina, em Santo André - SP, que vende doces, bolos, bolos de pote e cookies por encomenda.

Antes do sistema, os pedidos chegavam pelo WhatsApp e eram anotados no bloco de notas do celular, e a maior dificuldade era saber quanto cobrar por cada produto e quanto realmente sobrava de lucro. O sistema foi criado para organizar as encomendas e os pagamentos e mostrar o custo e o lucro de cada venda.

Projeto desenvolvido na disciplina de Projeto de Software (Experiência Prática), do curso de Análise e Desenvolvimento de Sistemas, ligado ao ODS 8 - Trabalho Decente e Crescimento Econômico.

Site publicado: https://api-connect-rafael-souza.vercel.app

## Funcionalidades

- Login para acessar o sistema
- Dashboard com um resumo das vendas
- Cadastro de clientes, produtos e sabores
- Cadastro de ingredientes com preço e tamanho da embalagem
- Receitas com cálculo do custo por unidade e preço sugerido de venda
- Registro de vendas com desconto, forma de pagamento e status (pendente ou pago)
- Pagamentos parciais, como o sinal de 50%, mostrando quanto falta receber
- Controle de caixa
- Relatórios de vendas, produto mais vendido e cliente que mais compra

## Tecnologias

- React 19
- Vite
- React Router
- JavaScript, HTML e CSS
- Hospedagem na Vercel

O back end fica na pasta `backend` deste mesmo repositório e foi feito em Java com Spring Boot e banco de dados PostgreSQL, hospedado no Render. O front end se comunica com ele por uma API REST.

## Estrutura de pastas

```
src/
  components/   componentes usados em várias telas (menu lateral)
  config/       configuração da URL da API e das chamadas com o token de login
  pages/        uma página para cada tela do sistema
  assets/       imagens e logo
```

## Como rodar o projeto

É preciso ter o Node.js instalado e o back end rodando.

1. Clonar o repositório

```
git clone https://github.com/rafa-dev200/kenia-cakes.git
cd kenia-cakes/frontend
```

2. Instalar as dependências

```
npm install
```

3. Criar o arquivo `.env` a partir do `.env.example` e colocar o endereço da API

```
VITE_API_URL=http://localhost:8080
```

4. Rodar em modo de desenvolvimento

```
npm run dev
```

O sistema abre em http://localhost:5173.

Para gerar a versão de produção use `npm run build`.

## Autor

Rafael Souza
