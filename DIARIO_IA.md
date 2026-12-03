# 🤖 Diário de Inteligência Artificial — Beleza Conectada

Este documento registra o histórico do desenvolvimento, decisões de arquitetura, correções de bugs, testes e a fundamentação técnica do motivo de existência de cada módulo no aplicativo **Beleza Conectada**.

---

## 📅 1. Histórico de Desenvolvimento e Decisões de Arquitetura

O desenvolvimento do **Beleza Conectada** foi realizado em etapas estruturadas, evoluindo a partir do código nativo Kotlin para garantir estabilidade, segurança e usabilidade na apresentação final.

### **Fases do Desenvolvimento:**
1. **Arquitetura MVVM e Separação de Camadas**:
   - *Por que existe*: A separação entre `data/` (Modelos e Repositórios), `ui/viewmodel/` (Lógica de Apresentação) e `ui/screens/` (Composables do Jetpack Compose) garante testabilidade, independência de interface e evita acoplamento de código.
2. **Autenticação Reativa e Persistência de Sessão (`AuthRepository` + `AuthStateListener`)**:
   - *Por que existe*: Para evitar desconexões forçadas e garantir que o Firebase Auth notifique o aplicativo reativamente quando um usuário entra ou sai da conta. O perfil no Firestore (`usuarios/{uid}`) é recuperado e mantido sintonizado com o UID original.
3. **Cálculo de Agendamento Sem Conflitos (`AgendamentoRepository`)**:
   - *Por que existe*: Para somar a duração de múltiplos serviços selecionados e calcular slots de horários livres no expediente (08:00 às 19:00), descontando o intervalo de almoço e bloqueando períodos ocupados por reservas ativas no Firestore.
4. **Monitoramento de Conexão em Tempo Real (`NetworkMonitor`)**:
   - *Por que existe*: Utiliza o `ConnectivityManager` para observar o estado da internet e impedir confirmações de agendamento quando o aparelho estiver offline, prevenindo inconsistências de gravação.
5. **Seletor de Mídia da Galeria Nativa (`ActivityResultContracts.GetContent`)**:
   - *Por que existe*: Elimina a necessidade de o usuário digitar URLs manualmente para capas, logos e serviços, permitindo a escolha direta de fotos do armazenamento do aparelho.
6. **Fluxo de Onboarding de Parceiros em 6 Etapas (`TelaCadastroParceiroWizard`)**:
   - *Por que existe*: Para guiar o proprietário do estabelecimento em passos intuitivos (Responsável, Dados Comerciais, Endereço por CEP, Fotos da Galeria, Primeiro Serviço e Horários) sem depender de APIs externas de CNPJ.

---

## 🛠️ 2. Problemas Identificados, Causas e Soluções com IA

### **1. Solução do Carregamento Infinito no Cadastro do Parceiro**
- **Sintoma**: Ao finalizar o cadastro do estabelecimento, o botão apresentava carregamento infinito.
- **Causa Real**: As chamadas assíncronas ao Firebase Firestore dependiam exclusivamente de `addOnSuccessListener`. Em cenários de oscilação de rede, o indicador `carregandoCadastro = true` permanecia ativo.
- **Solução**: Uso de `addOnCompleteListener` garantindo o encerramento do carregamento (`carregandoCadastro = false`) e disparo do callback `onSucesso()` com navegação para o painel.

### **2. Resolução do Congelamento de GPS (ANR)**
- **Sintoma**: A busca por localização travava a interface ao abrir o app.
- **Causa Real**: O método síncrono `Geocoder.getFromLocation()` era executado na Main Thread.
- **Solução**: Execução no contexto de I/O em background via `lifecycleScope.launch(Dispatchers.IO)`.

### **3. Suporte Completo a Acentos e UTF-8 em Português**
- **Sintoma**: Dificuldade na digitação de acentos circunflexos e til.
- **Causa Real**: Configurações restritivas de máscaras em campos de texto.
- **Solução**: Padronização de `OutlinedTextField` com codificação UTF-8 padrão, aceitando livremente acentos agudos, circunflexos, crases e cedilha (*você, informações, serviços, descrição*).

### **4. Isolamento do Cache de Favoritos no Logout**
- **Sintoma**: Usuários deslogados visualizavam corações marcados do usuário anterior.
- **Causa Real**: O conjunto `favoritosIds` na memória do ViewModel não era resetado no evento de saída.
- **Solução**: Adição do método `limparFavoritos()` acionado ao deslogar na `MainActivity.kt`.

---

## 📊 3. Testes Executados e Resultados Reais

| Fluxo Testado | Status | Resultado Observado |
| :--- | :---: | :--- |
| **Compilação Geral (`app:assembleDebug`)** | ✅ Aprovado | Build concluído com status `BUILD SUCCESSFUL`. |
| **Login e Registro de Cliente** | ✅ Aprovado | Sessão mantida reativamente via `AuthStateListener`. |
| **Wizard de Cadastro de Parceiro (6 Etapas)** | ✅ Aprovado | Concluído sem carregamento infinito; redirecionamento correto. |
| **Seleção de Fotos da Galeria Nativa** | ✅ Aprovado | Fotos selecionadas do dispositivo exibem prévia instantânea. |
| **Busca de Endereço por CEP** | ✅ Aprovado | Consulta na ViaCEP/BrasilAPI autopreenche rua, bairro e cidade. |
| **Agendamento de Múltiplos Serviços** | ✅ Aprovado | Soma dinâmica de valores R$ e bloqueio anti-spam para horários duplicados. |
| **Remoção de Emojis da Interface** | ✅ Aprovado | Interface limpa e padronizada com ícones do Material Design 3. |

---

## 👥 4. Equipe de Desenvolvimento

- João
- Gabriel
- Mariana
- Nicolas
