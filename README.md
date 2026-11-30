# Beleza Conectada 💇‍♀️💅✨

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue?logo=jetpackcompose)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-orange)
![Firebase](https://img.shields.io/badge/Database-Firebase%20Firestore%20(Offline%20Cache)-red?logo=firebase)

O **Beleza Conectada** é um aplicativo nativo para Android desenvolvido com **Jetpack Compose** e **Arquitetura MVVM**. Ele tem como objetivo conectar clientes a salões de beleza, barbearias, manicures e clínicas de estética da sua região, permitindo a descoberta de serviços, filtragem avançada, agendamento e gerenciamento de estabelecimentos parceiros.

---

## 🚀 Funcionalidades Principais

- **📍 Localização e GPS Assíncrono**:
  - Detecção automática do bairro e cidade do usuário em segundo plano via `LocationServices` e `Geocoder` (com Corrotinas em `Dispatchers.IO` para evitar travamentos da System UI).
  - Tela de boas-vindas com solicitação intuitiva de permissões de GPS e Calendário.

- **🏠 Dashboard Inicial & Categorias**:
  - Organização em 8 categorias principais: *Cabelos, Unhas, Barbearia, Estética & Massagem, Sobrancelha, Maquiagem, Depilação e Outros Serviços*.
  - Seção com os estabelecimentos **Recomendados e Melhores Avaliados**.

- **🔍 Busca & Filtros Dinâmicos**:
  - Barra de pesquisa textual por nome do salão ou serviço.
  - Modal de filtragem com **Slider interativo de distância (2 km a 200 km)** e filtro por faixa de preço (`$$`, `$$$`, `$$$$`).

- **🔐 Autenticação Completa & Perfis (Firebase Auth + Firestore)**:
  - Perfis distintos para **Cliente** e **Estabelecimento**.
  - Formulário completo com validação em tempo real: *Nome, Sobrenome, Telefone, Data de Aniversário, Sexo/Gênero, E-mail, Senha e Confirmação de Senha*.
  - Termos de uso e autorização obrigatórios no cadastro.
  - **Recuperação de Senha**: Opção *"Esqueceu a senha?"* que envia link seguro de redefinição via e-mail.
  - Trava de segurança com verificação de e-mail obrigatória antes do acesso.

- **🌐 Consumo de API Externa (BrasilAPI com Retrofit & Corrotinas)**:
  - Consulta automática de CNPJ de 14 dígitos com verificação na Receita Federal e autopreenchimento do nome do estabelecimento.
  - Consulta de CEP de 8 dígitos com localização do endereço completo.
  - Tratamento de exceções para falhas de rede (`UnknownHostException`, `IOException`) com avisos amigáveis.

- **📦 Persistência e Cache Offline (Firebase Firestore)**:
  - Salva perfis e dados de usuários no Firestore com **Persistent Local Cache** ativado, garantindo funcionamento contínuo mesmo offline.

---

## 🛠️ Tecnologias e Bibliotecas Utilizadas

| Categoria | Tecnologia / Biblioteca |
| :--- | :--- |
| **Linguagem** | Kotlin (100% Nativo) |
| **Arquitetura** | MVVM (Model-View-ViewModel) |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Navegação** | Compose Navigation (`NavHost` + `BottomNavigation`) |
| **Concorrência** | Kotlin Coroutines & `viewModelScope` / `lifecycleScope` |
| **Rede / API** | Retrofit 2 + Gson Converter + OkHttpClient (Timeouts) |
| **Banco de Dados** | Firebase Firestore (com Persistent Offline Cache) |
| **Autenticação** | Firebase Auth (Email/Senha, Verificação de E-mail, Password Reset) |
| **Imagens** | Coil Compose (Carregamento e Cache de Imagens) |
| **Localização** | Google Play Services Location + Geocoder Assíncrono |

---

## 🏗️ Estrutura da Arquitetura (MVVM)

```
com.example.belezaconectada
├── data
│   ├── model          # Data Classes (CnpjResposta, CepResposta, Estabelecimento)
│   ├── remote         # Interfaces Retrofit e Cliente de Rede (BrasilApiService, RetrofitClient)
│   └── repository     # Repositórios de Dados (AuthRepository, BrasilApiRepository)
├── ui
│   ├── components     # Componentes Reutilizáveis (BotaoBarra, Cards)
│   ├── screens        # Telas da Aplicação (TelaInicio, TelaExplorar, TelaLoginCadastro, etc.)
│   ├── theme          # Cores, Tipografia e Temas do Material Design 3
│   └── viewmodel      # ViewModels (AuthViewModel, ExplorarViewModel)
└── MainActivity.kt    # Ponto de entrada, Permissões e Rotas de Navegação
```

---

## 📦 Requisitos e Instruções de Execução

### **Requisitos Prévios**
- **Android Studio**: Android Studio Ladybug / Jellyfish ou superior.
- **JDK**: Java 11 ou superior.
- **SDK Android**: Min SDK 24 (Android 7.0) e Target SDK 37 (Android 15+).

### **Como Executar o Projeto**
1. Clone este repositório no seu computador:
   ```bash
   git clone https://github.com/NicolasPer23/BelezaConectada..git
   ```
2. Abra o **Android Studio**.
3. Selecione **File > Open** e escolha a pasta clonada `BelezaConectada1`.
4. Aguarde a sincronização do Gradle (*Gradle Build / Sync*).
5. Selecione um emulador (ex: *Pixel 6 - API 34*) ou dispositivo físico via USB.
6. Clique no botão **Run ▶ (Shift + F10)**.

### **Como Gerar o APK Assinado / Debug**
Para gerar o pacote APK compilado para instalação direta no celular:
```bash
./gradlew assembleDebug
```
O arquivo APK gerado estará em:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 📜 Licença e Créditos

Desenvolvido por **Nicolas** como projeto prático de Desenvolvimento Mobile Android.
