# ⚙️ Central Logística Midea - Backend (API REST & Processamento)

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-F2F4F9?style=for-the-badge&logo=spring-boot)
![MongoDB](https://img.shields.io/badge/MongoDB-4EA94B?style=for-the-badge&logo=mongodb&logoColor=white)
![Apache Maven](https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=Apache%20Maven&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-131415?style=for-the-badge&logo=railway&logoColor=white)

API REST robusta responsável por gerenciar a lógica de negócios, banco de dados e regras de operação da Central Logística (Estrela Assistência Técnica / Midea).

---

## 📖 Contexto do Projeto e a Dor Real

Este projeto nasceu de uma necessidade crítica na operação logística: **a falta de rastreabilidade e visão em tempo real**.

Como **Supervisor de Logística**, iniciei o controle da operação "arrumando a casa" através da criação de um ecossistema baseado em planilhas Excel avançadas. Contudo, com o aumento do volume diário de dados, a atualização manual tornou-se um gargalo operacional inviável.

Para resolver o meu próprio problema e automatizar o setor, desenvolvi esta API em **Spring Boot**. O grande diferencial deste backend é a sua capacidade de "ingerir" e interpretar as planilhas Excel que minha equipe já utilizava. Usando a biblioteca **Apache POI**, a API extrai os dados brutos de *Carga Histórica* e *Planilha Diária*, trata os dados, aplica regras de negócio (como evitar duplicidade e mesclar históricos logísticos) e salva tudo de forma não relacional no **MongoDB**.

## ✨ Arquitetura e Funcionalidades

- 📊 **Integração com Excel:** Endpoints construídos com `MultipartFile` que realizam o parse completo de arquivos `.xlsx` e `.xls`.
- 🧠 **Motor de Regras de Negócio:** Algoritmo interno que avalia strings "sujas" do Excel ("Separada", "Em trânsito", "Aguardando") e as converte para `Enums` padronizados dentro da API.
- ⏱️ **Cálculos de SLA e Produtividade:** Rotas preparadas para retornar agregações de dias em atraso, contagem de SLA e filtragem avançada por região/técnicos para o Frontend.
- 🗄️ **MongoDB Nativo:** Estrutura de dados baseada na anotação `@Document`, totalmente otimizada para buscas rápidas e flexibilidade de campos (NoSQL).
- 🌐 **Configuração de CORS e Nuvem:** Preparado nativamente para receber requisições de Frontends hospedados em nuvem (ex: Vercel) e fallback inteligente de variáveis de ambiente.

## 🚀 Tecnologias Utilizadas

* **Linguagem:** Java 17+
* **Framework:** Spring Boot 3
* **Banco de Dados:** Spring Data MongoDB
* **Processamento de Arquivos:** Apache POI
* **Gerenciamento de Dependências:** Maven
* **Hospedagem:** Railway

## 🔐 Variáveis de Ambiente

O projeto utiliza fallback inteligente. Para rodar em produção (como no Railway), é necessário configurar a seguinte variável. Caso não exista, o sistema assumirá o ambiente local.

| Variável | Descrição | Default (Local) |
| :--- | :--- | :--- |
| `MONGO_URI` | URL de conexão com o cluster do MongoDB Atlas | `mongodb://localhost:27017/midea_logistica` |
| `PORT` | Porta de exposição da API | `8080` |

## 🔌 Estrutura da API (Principais Endpoints)

* `POST /upload-diario` - Importa a planilha diária do iService.
* `POST /upload-historico` - Importa a carga histórica da Midea.
* `POST /upload-historico-separacao` - Lê dados de técnicos e envios e mescla com os registros existentes.
* `GET /todas` - Retorna a base completa ordenada por tempo de SLA.
* `PUT /{numeroOs}/status` - Atualiza o status logístico da OS informada.
* `DELETE /limpar-banco` - Reseta a base de dados (Modo Dev).

## 🛠️ Como rodar a API localmente

1. Clone este repositório:
   ```bash
   git clone [https://github.com/SEU_USUARIO/midea-backend.git](https://github.com/SEU_USUARIO/midea-backend.git)