# Nutrir com aGente

Aplicativo Android do projeto **Nutrir com aGente** (CNPq) para acompanhamento nutricional de crianças na primeira infância.

O app permite cadastrar crianças, registrar medidas, calcular a classificação nutricional com base no IMC/Z-score (referência OMS) e consultar orientações alimentares por faixa etária.

## Funcionalidades

- **Autenticação**: login/cadastro de usuário com Firebase Authentication.
- **Cadastro de crianças**: registro de dados como nome, idade (meses), sexo, peso e altura.
- **Avaliação nutricional**:
  - cálculo de IMC;
  - cálculo de Z-score com tabelas LMS da OMS (0–5 anos);
  - classificação nutricional: *Eutrofia, Risco de sobrepeso, Sobrepeso, Obesidade, Magreza, Magreza acentuada*.
- **Acompanhamento**: listagem de crianças com contadores por situação nutricional e histórico de avaliações.
- **Orientações nutricionais**: conteúdos por faixa etária (0 a 6 meses, 7 a 11 meses, 12 meses a 2 anos ou mais).
- **Formulários de consumo alimentar**: registro de respostas por avaliação.
- **Suporte offline**: uso de cache local do Firestore para leitura/funcionamento sem conexão.

## Tecnologias

- **Linguagem**: Kotlin
- **UI**: Android Views + ViewBinding, Material Components, Navigation Component
- **Arquitetura**: MVVM (ViewModel + StateFlow)
- **Injeção de dependência**: Hilt
- **Backend (Firebase)**:
  - Firebase Authentication
  - Cloud Firestore
  - Firebase Analytics
  - Firebase Crashlytics
- **Assíncrono**: Kotlin Coroutines / Flow
- **Outros**: Lottie, AndroidX Startup

## Estrutura do projeto (resumo)

```text
app/src/main/java/com/example/nutriragente/
├── data/
│   ├── model/          # Modelos (ex.: Crianca, formulários)
│   └── repository/     # Repositórios (Firestore/Auth) e conteúdo das orientações
├── di/                 # Módulos Hilt
├── startup/            # Inicialização (ex.: Firebase via App Startup)
├── ui/
│   ├── login/          # Fluxo de autenticação
│   ├── home/           # Lista, contadores e histórico
│   └── avaliacao/      # Cadastro/avaliação e orientações
└── util/               # Utilitários
```

## Pré-requisitos

- Android Studio (versão recente compatível com AGP do projeto)
- JDK 11
- Android SDK 36 (compileSdk do projeto)
- Dispositivo/emulador Android com **minSdk 28** (Android 9.0+)

## Configuração do Firebase

O projeto usa Firebase. Para executar localmente:

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/).
2. Adicione um app Android com o pacote: `com.example.nutriragente`.
3. Baixe o arquivo `google-services.json` e coloque em `app/google-services.json`.
4. Ative no Firebase os serviços utilizados:
   - Authentication
   - Cloud Firestore
   - (opcional) Analytics / Crashlytics

> Observação: o `google-services.json` não deve ser versionado com credenciais sensíveis fora do ambiente esperado do projeto.

## Como executar

1. Clone o repositório:
   ```bash
   git clone <url-do-repositorio>
   cd App-Nutrir-com-Agente
   ```
2. Abra o projeto no Android Studio.
3. Configure o `app/google-services.json` (ver seção acima).
4. Sincronize o Gradle.
5. Execute no emulador ou dispositivo físico:

   ```bash
   ./gradlew :app:assembleDebug
   ```

## Build

```bash
# Build debug
./gradlew :app:assembleDebug

# Build release (minify/shrink habilitados)
./gradlew :app:assembleRelease
```

## Observações

- A classificação nutricional é calculada a partir do Z-score (tabelas LMS da OMS) para crianças de 0 a 5 anos.
- O app inicializa o Firebase via AndroidX App Startup (o `FirebaseInitProvider` padrão é desativado no manifesto).

## Licença

Projeto desenvolvido pela CNPq
