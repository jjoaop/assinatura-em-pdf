# PDF-Sign

Aplicação Java Spring Boot para **upload**, **visualização** e **assinatura digital** de PDFs.  
Utiliza [Apache PDFBox](https://pdfbox.apache.org/) para manipulação de arquivos PDF.

## Funcionalidades

- Upload de arquivos PDF
- Renderização de páginas em PNG
- Inserção de assinatura digital em qualquer posição
- Retorno do PDF assinado para download

## Limitações

- Funciona apenas em Desktop

## Tecnologias

- **Java 17**
- **Spring Boot 3.5.4**
- **Apache PDFBox 2.0.30**
- Maven Wrapper (`mvnw`)

## Estrutura do Projeto

src/
└── main/
├── java/
│ └── com/
│ └── assinaturapdf/
│ ├── pdf_sign/pdf/ # Lógica de manipulação do PDF
│ ├── storage/ # Serviços de armazenamento temporário
│ └── web/ # Controllers REST
└── resources/
└── static/ # Frontend (HTML/CSS/JS)


### 1. Clonar o repositório
```bash
git clone https://github.com/jjoaop/assinatura-em-pdf.git
cd pdf-sign
2. Rodar com Maven Wrapper

No Windows:
.\mvnw clean spring-boot:run

No Linux/Mac:
./mvnw clean spring-boot:run

3. Acessar a aplicação
Após iniciar, acesse: http://localhost:8080


Build para Produção
Gerar .jar executável: .\mvnw clean package

O arquivo será gerado em: target/pdf-sign-0.0.1-SNAPSHOT.jar


Rodar o jar: java -jar target/pdf-sign-0.0.1-SNAPSHOT.jar

API Endpoints
Método	Endpoint	Descrição
POST	/upload	Faz upload de um PDF
GET	/page/{index}	Renderiza página como imagem PNG
POST	/sign	Insere assinatura no PDF

Licença: Total (comercial, nao comercial e pessoal) sem necessiade de crédito ou atribuição.
