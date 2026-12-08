# Lumiere

App Android para registrar e avaliar os filmes que você já assistiu.
## Demonstração

| Filmes e séries por gênero | Marcar, avaliar e acompanhar |
|---|---|
| <img src="screenshots/demo.gif" width="240" alt="Home com filmes e séries por gênero">|

## Funcionalidades
- Filmes e séries, com Home organizada por gêneros e busca unificada
- Detalhes do filme e serie com sinopse e elenco
- Marcar como "Já vi", "Quero ver" e "Favorito", com nota em estrelas
- Perfil com estatísticas
- Cadastro, login e recuperação de senha por e-mail (Firebase Authentication)
- Sincronização da lista entre aparelhos (Cloud Firestore)
- Home organizada por gêneros (Populares, Ação, Aventura, Comédia, Drama, Terror, Ficção científica, Animação e Romance)

## Tecnologias
Kotlin · XML · ViewBinding · MVVM · Navigation Component · Retrofit · Room · Coroutines/Flow · Glide · Firebase Authentication · Cloud Firestore

## Modelo de dados (Firestore)
`users/{uid}/movies/{id}` — um documento por título marcado pelo usuário (`{id}` para filmes e `tv_{id}` para séries), com título, pôster, status (visto, quero ver, favorito), nota e data de atualização.

## Sincronização
Com uma conta, a lista de filmes é sincronizada com o Cloud Firestore: ao entrar, o app junta a lista do aparelho com a da nuvem (vence a alteração mais recente) e, ao abrir, usa a nuvem como referência. Ao sair, a lista local é limpa. Sem conta, tudo fica só no aparelho.

## Testar o app
Baixe o APK na aba [Releases](https://github.com/yurifariasx/lumiere/releases), instale em um celular Android e crie uma conta pelo próprio app para testar o login e a sincronização.

## Limitações atuais
- Não há registro de exclusões: apagar um filme num aparelho offline pode fazer outro aparelho com a lista antiga recriá-lo no próximo login.
- A lista só é atualizada ao abrir o app ou ao entrar (sem atualização em tempo real).

## Créditos
This product uses the TMDB API but is not endorsed or certified by TMDB.
Ícones: [Lucide](https://lucide.dev) (licença ISC)
Fonte: Poppins (SIL Open Font License)