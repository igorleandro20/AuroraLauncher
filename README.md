# Aurora Launcher

Launcher Android para Android TV e Google TV, escrito em Kotlin com Jetpack Compose, TV Foundation, DataStore e arquitetura MVVM.

## Requisitos de build

- JDK 17
- Gradle 8.9 ou compatível com Android Gradle Plugin 8.7.3
- Android SDK Platform 35 e Build Tools instalados

Na raiz do projeto, execute:

```sh
gradle :app:assembleDebug
```

Ou importe a raiz no Android Studio e sincronize o projeto Gradle.

## Recursos

- Activity HOME/LEANBACK_LAUNCHER, banner e ícone de TV
- Descoberta de apps Leanback/launcher com atualização após alterações de pacotes
- Favoritos ordenáveis persistidos com Preferences DataStore
- Busca de apps e recomendações, biblioteca, carrossel de destaque e rails navegáveis por controle remoto
- Grade TV/mobile filtrável, menus de contexto e atalhos para configurações do sistema
- Canais de TV consultados via TvContractCompat quando disponíveis, com conteúdo local como fallback
- Preferências de fileiras, papel de parede, gradiente Aurora e backup/restauração da ordem
