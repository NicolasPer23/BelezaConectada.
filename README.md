# Beleza Conectada — Plataforma de Agendamentos e Beleza

O **Beleza Conectada** é um aplicativo nativo Android desenvolvido em **Kotlin** com **Jetpack Compose** e **Arquitetura MVVM**. A plataforma conecta clientes a salões de beleza, barbearias, esmalterias e clínicas de estética, oferecendo busca com filtros, agendamento de múltiplos serviços sem conflito de horários, seleção de fotos da galeria nativa, gestão de equipe de funcionários e área administrativa para parceiros.

---

## 🚀 Principais Funcionalidades

- **Navegação & UI Profissional**:
  - Interface moderna desenvolvida em **Material Design 3**, livre de emojis e com ícones vetorizados padronizados.
  - Navegação fluida via **Compose Navigation** com Bottom Bar intuitiva.

- **Cards e Detalhes de Estabelecimentos**:
  - Cards com fotografia da fachada em destaque, badge da logomarca, nota de avaliação, quantidade de avaliações, localização e botão de favoritar com coração animado.
  - Página de detalhes completa com imagem de capa, logo, seção sobre o estabelecimento, atalho de contato por **WhatsApp Comercial** e galeria de portfólio de trabalhos com zoom ampliado.

- **Favoritos Sincronizados no Firestore**:
  - Persistência na coleção `usuarios/{uid}/favoritos/{estId}` no Firestore.
  - Isolamento completo de favoritos para usuários visitantes/deslogados com limpeza automática no logout.

- **Agendamento de Múltiplos Serviços & Proteção Anti-Spam**:
  - Seleção simultânea de múltiplos serviços de um mesmo salão com cálculo automático de valor total R$ e duração total em minutos.
  - Diálogo modal de confirmação com resumo antes de finalizar.
  - Validação anti-spam que impede reservas duplicadas ativas para o mesmo cliente, horário e salão.
  - Bloqueio de reservas offline com detecção de rede em tempo real via `ConnectivityManager`.

- **Cadastro de Parceiros em 6 Etapas (Wizard)**:
  - Fluxo intuitivo (*1. Responsável, 2. Informações Comerciais & Quantidade de Funcionários, 3. Localização por CEP ViaCEP/BrasilAPI, 4. Identidade Visual e Fotos da Galeria, 5. Primeiros Serviços, 6. Horários de Atendimento & Resumo*).
  - Seleção nativa de fotos da galeria do dispositivo (`ActivityResultContracts.GetContent()`).

- **Gerenciamento do Salão & Equipe de Funcionários**:
  - Painel administrativo do parceiro com controle de agendamentos recebidos (*Todos, Confirmados, Concluídos*), alteração de status e cadastro de equipe/funcionários.

---

## 🛠️ Tecnologias Utilizadas

| Categoria | Tecnologia / Biblioteca |
| :--- | :--- |
| **Linguagem** | Kotlin (100% Nativo) |
| **Arquitetura** | MVVM (Model-View-ViewModel) |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Navegação** | Compose Navigation (`NavHost` + `Scaffold`) |
| **Concorrência** | Kotlin Coroutines & `viewModelScope` / `lifecycleScope` |
| **Rede / CEP** | Retrofit 2 + Gson Converter + ViaCEP / BrasilAPI |
| **Banco de Dados** | Firebase Firestore (com Persistent Local Cache) |
| **Autenticação** | Firebase Auth (AuthStateListener, Email/Senha, Password Reset) |
| **Imagens** | Coil Compose + Activity Result Photo Picker |
| **Localização** | Google Play Services Location + Geocoder Assíncrono (`Dispatchers.IO`) |

---

## 👥 Equipe de Desenvolvimento

- João
- Gabriel
- Mariana
- Nicolas

---

## 📦 Como Executar o Projeto

1. Clone o repositório:
   ```bash
   git clone https://github.com/NicolasPer23/BelezaConectada..git
   ```
2. Abra o projeto no **Android Studio**.
3. Aguarde o término da sincronização do Gradle (*Gradle Sync*).
4. Conecte um dispositivo físico via USB ou inicie um emulador Android (API 24+).
5. Clique em **Run ▶ (Shift + F10)** ou compile o APK pelo terminal:
   ```bash
   ./gradlew assembleDebug
   ```
