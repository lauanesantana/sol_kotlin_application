# 🌞 Sol — Venha Brincar!

Aplicativo Android em **Kotlin** que apoia a aprendizagem de crianças da educação básica com **jogos educativos**. Responsáveis e educadores podem cadastrar crianças, acompanhar o desempenho delas e enviar relatórios por e-mail.

<p align="center">
  <img src="Prototipação/prototipacao-sol.png" alt="Protótipo do app Sol" width="700"/>
</p>

---

## ✨ Funcionalidades

### 👤 Conta do responsável
- Cadastro, login e sessão do usuário logado.
- Perfil com edição de dados e escolha de avatar.

### 🧒 Gestão de crianças (CRUD)
- Cadastro de crianças com nome, idade e foto.
- Lista com `RecyclerView` e tela de detalhes.
- Edição e exclusão com confirmação.
- **Relatório de desempenho por e-mail**, via `Intent.ACTION_SENDTO`.

### 🎮 Jogos educativos (com progresso salvo)
| Jogo | O que trabalha |
|---|---|
| 🃏 Jogo da Memória | Memória visual e atenção, com registro do tempo de cada partida |
| ❌ Jogo da Velha | Raciocínio lógico e estratégia contra o app |
| 🔠 Complete a Sequência | Reconhecimento da ordem alfabética, com fases configuráveis |

## 🛠️ Tecnologias e conceitos

- **Kotlin** + **Android SDK** (minSdk 24)
- **Room** (SQLite) com entidades, **DAOs** e `@Query`
- **Kotlin Coroutines** (`lifecycleScope` + `Dispatchers.IO`) para acesso ao banco fora da thread principal
- `RecyclerView` com **Adapters** customizados
- **Intents** explícitas (navegação) e implícitas (e-mail)
- Material Components e ConstraintLayout
- Projeto organizado em pacotes: `ui`, `adapter`, `model` e `data`

## 🗂️ Estrutura

```
app/src/main/java/com/example/sol/
├── ui/        # Activities (login, perfil, crianças, jogos)
├── adapter/   # CartaAdapter, CriancaAdapter
├── model/     # Carta, FaseConfig
└── data/      # AppDatabase (Room), entidades e DAOs
```

## ▶️ Como executar

1. Clone o repositório e abra a pasta `Sol` no **Android Studio**.
2. Aguarde o **Gradle Sync**.
3. Rode o app em um emulador ou dispositivo com Android 7.0 ou superior.

## 👩‍💻 Desenvolvimento

Projeto final da disciplina de **Desenvolvimento para Dispositivos Móveis**, do curso de **ADS no IFSP Campus Araraquara**.
Desenvolvido por **Lauane Alves Santana** e **Maria Luiza Martins Nunes**.
