# Lumiere

App Android para registrar e avaliar os filmes que você já assistiu.
## Demonstração

<img src="screenshots/demo.gif" width="260" alt="Demonstração do app Lumiere">

## Funcionalidades
- Filmes populares e busca por título
- Detalhes do filme com sinopse e elenco
- Marcar como "Já vi", "Quero ver" e "Favorito", com nota em estrelas
- Perfil com estatísticas
- Cadastro e login com e-mail e senha (Firebase Authentication), com sessão persistente e logout.
- Recuperação de senha por e-mail
- Marcações salvas também na nuvem (Cloud Firestore) para usuários logados

## Tecnologias
Kotlin · XML · ViewBinding · MVVM · Navigation Component · Retrofit · Room · Coroutines/Flow · Glide · Firebase Authentication · Cloud Firestore

## Como rodar
1. Crie uma chave de API no TMDB e adicione `TMDB_API_KEY=sua_chave` ao arquivo `local.properties`
2. Crie um projeto no [Firebase](https://console.firebase.google.com), registre um app Android com o mesmo `applicationId` do projeto e ative o login por e-mail e senha (Authentication)
3. crie também um banco no Firestore (modo produção) e publique as regras do arquivo firestore.rules
4. Baixe o `google-services.json` e coloque na pasta `app/`
4. Rode o app pelo Android Studio

## Modelo de dados (Firestore)
`users/{uid}/movies/{movieId}` — um documento por filme marcado pelo usuário, com título, pôster, status (visto, quero ver, favorito), nota e data de atualização. As regras de segurança permitem que cada usuário acesse apenas os próprios dados.

## Sincronização
Com uma conta, a lista de filmes é sincronizada com o Cloud Firestore: ao entrar, o app junta a lista do aparelho com a da nuvem (vence a alteração mais recente) e, ao abrir, usa a nuvem como referência. Ao sair, a lista local é limpa. Sem conta, tudo fica só no aparelho.

## Limitações atuais
- Não há registro de exclusões: apagar um filme num aparelho offline pode fazer outro aparelho com a lista antiga recriá-lo no próximo login.
- A lista só é atualizada ao abrir o app ou ao entrar (sem atualização em tempo real).

## Créditos
This product uses the TMDB API but is not endorsed or certified by TMDB.
Ícones: [Lucide](https://lucide.dev) (licença ISC)
Fonte: Poppins (SIL Open Font License)