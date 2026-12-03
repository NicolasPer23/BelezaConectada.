# 🤖 Diário de Inteligência Artificial — Beleza Conectada

Este documento registra o histórico de engenharia de software, decisões de arquitetura, correções de bugs e otimizações desenvolvidas com o auxílio de modelos de Inteligência Artificial no projeto **Beleza Conectada**.

---

## 📅 1. Visão Geral e Histórico de Desenvolvimento

O desenvolvimento foi conduzido de forma iterativa, evoluindo o aplicativo de um protótipo inicial para uma plataforma comercial completa com suporte ao Firebase, Jetpack Compose, Material Design 3 e arquitetura MVVM.

### **Fases do Desenvolvimento:**
1. **Modelagem & MVVM**: Criação dos modelos de dados (`Estabelecimento`, `Servico`, `Agendamento`, `PerfilUsuario`, `Profissional`) e separação em Repositórios e ViewModels.
2. **Autenticação Firebase Auth + Firestore**: Implementação do `AuthStateListener` para persistência reativa da sessão, verificação de e-mail e auto-recuperação/criação de perfil no Firestore sem duplicações.
3. **Multi-Serviços e Agendamento Sem Conflitos**: Algoritmo de cálculo de horários disponíveis considerando horário de abertura (08:00), fechamento (19:00), almoço bloqueado (12:00-13:00), duração total combinada dos serviços e agendamentos existentes.
4. **Monitoramento Offline**: Integração com `ConnectivityManager` via `NetworkMonitor` para bloquear confirmações sem conexão com a internet.
5. **Ajustes de UI e Remoção de Emojis**: Padronização da identidade visual sem emojis, utilizando ícones vetorizados do Material Design 3.
6. **Seleção de Fotos Nativa da Galeria**: Substituição de URLs manuais por seletor da galeria nativa Android (`ActivityResultContracts.GetContent()`).
7. **Solução do Carregamento Infinito**: Resolução do travamento no cadastro de parceiro com fechamento garantido do indicador de carregamento em bloco `finally`.
8. **Gestão de Equipe / Funcionários**: Pergunta de quantidade de funcionários e telas para cadastro e vinculação de profissionais.

---

## 🛠️ 2. Problemas Identificados e Soluções Técnicas

### **Problema 1: Congelamento da Interface ao Obter GPS (ANR)**
- **Causa**: O método `Geocoder.getFromLocation()` rodava na Thread principal da UI, travando o aplicativo em conexões lentas.
- **Solução com IA**: Transferência da execução para o contexto `Dispatchers.IO` via `lifecycleScope.launch(Dispatchers.IO)` na `MainActivity.kt`.

### **Problema 2: Reconhecimento de Usuários Existentes e Logout Forçado**
- **Causa**: O login deslogava contas existentes que não possuíam o e-mail verificado imediatamente.
- **Solução com IA**: Adição do `addAuthStateListener` no `AuthRepository.kt` com propriedade `@Composable` reativa `var currentUser by mutableStateOf(...)`, permitindo que o app reconheça o usuário autenticado em tempo real.

### **Problema 3: Travamento em Carregamento Infinito no Cadastro Wizard**
- **Causa**: Exceções assíncronas durante o salvamento do documento no Firestore não acionavam o callback de término.
- **Solução com IA**: Garantia do acionamento de `carregandoCadastro = false` tanto no `addOnSuccessListener` quanto no `addOnFailureListener`/`addOnCompleteListener` no `AuthRepository.kt`.

### **Problema 4: Caracteres e Acentos da Língua Portuguesa**
- **Causa**: Alguns campos utilizavam teclados ou regexes com filtros restritivos de caracteres.
- **Solução com IA**: Padronização dos `OutlinedTextField` com suporte livre a codificação UTF-8 e acentuação da língua portuguesa (*você, informações, descrição, serviços, São Paulo*).

### **Problema 5: Isolamento de Favoritos e Logout Limpo**
- **Causa**: O cache de favoritos permanecia marcado na tela mesmo após realizar logout.
- **Solução com IA**: Criação da função `limparFavoritos()` no `FavoritosRepository.kt` e `ExplorarViewModel.kt`, acionada automaticamente ao deslogar na `MainActivity.kt`.

---

## 👥 3. Equipe de Desenvolvimento

- João
- Gabriel
- Mariana
- Nicolas

---

## ✅ 4. Conclusão dos Testes e Estado Final do Projeto

Todas as funcionalidades foram compiladas via Gradle (`app:assembleDebug`) com status `BUILD SUCCESSFUL`, testadas e sincronizadas no GitHub. O aplicativo está estável, funcional e pronto para apresentação.
