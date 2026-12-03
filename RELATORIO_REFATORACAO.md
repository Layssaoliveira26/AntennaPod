# Relatório de refatorações para reúso — AntennaPod

- Agente/modelo: Claude Code — Claude Opus 5.5 (`claude-opus-5-5`)
- Commit base: `f196548ce87fa92f7ab9ffaa3692e9ab5f70acfc` (`master`)
- Branch: `refatoracao/claude-opus-5.5`
- Referencial: `llms/REFERENCIAL_REUSO_SOFTWARE.md`

## R1. Algoritmo de limpeza de episódios baseado em candidatos

1. **Título:** Template Method para algoritmos de limpeza.
2. **Objetivo de reúso:** compartilhar o fluxo de seleção e exclusão de episódios baixados.
3. **Práticas:** 2.1 extração e centralização; 2.2 abstração e parametrização.
4. **Problema:** `APCleanupAlgorithm`, `APQueueCleanupAlgorithm` e `ExceptFavoriteCleanupAlgorithm` repetiam `performCleanup`, `getCandidates` e `getReclaimableItems`. Mudavam só o critério do candidato e a ordenação.
5. **Alteração:** nova classe abstrata com o fluxo fixo. As subclasses fornecem `isCleanupCandidate`, `getDeletionOrder` e `getLogTag`. Um novo algoritmo só precisa implementar esses ganchos.
6. **Arquivos/símbolos:**
   - `net/download/service/.../autodownload/CandidateBasedCleanupAlgorithm.java` (novo): `performCleanup`, `getReclaimableItems`, `getCandidates`.
   - `APCleanupAlgorithm.java`, `APQueueCleanupAlgorithm.java`, `ExceptFavoriteCleanupAlgorithm.java`: passam a herdar dela; implementam os três ganchos.
7. **GoF:** Template Method. `performCleanup` define o esqueleto invariante (consultar, filtrar, ordenar, excluir, registrar). As subclasses concretas redefinem apenas os passos variáveis. Isso corresponde à intenção do padrão.
8. **Impactos/limitações:** `APCleanupAlgorithm` calcula a data-limite por item a partir do mesmo `now`; o resultado é o mesmo. `APNullCleanupAlgorithm` fica fora, porque não seleciona candidatos.

## R2. Buscador de podcasts HTTP/JSON reutilizável

1. **Título:** Classe base `JsonPodcastSearcher`.
2. **Objetivo de reúso:** reutilizar o fluxo de busca remota entre provedores.
3. **Práticas:** 2.1; 2.2; 2.4 dependência de abstrações.
4. **Problema:** Fyyd, iTunes e Podcast Index repetiam codificação da consulta, chamada OkHttp, verificação de resposta, mapeamento JSON e configuração Rx. Os buscadores sem lookup também repetiam `lookupUrl` e `urlNeedsLookup`.
5. **Alteração:** a base implementa `search` e os padrões de lookup. Ganchos: `getSearchUrl`, `parseSearchResults`, `buildRequest` e `getSearchScheduler`. O helper `parseResultArray` converte arrays JSON em `PodcastSearchResult` a partir dos nomes de campo.
6. **Arquivos/símbolos:**
   - `net/discovery/.../JsonPodcastSearcher.java` (novo).
   - `FyydPodcastSearcher`: ganchos; mantém o scheduler `computation`.
   - `ItunesPodcastSearcher`: ganchos; mantém o próprio `lookupUrl`.
   - `PodcastIndexPodcastSearcher`: `buildAuthenticatedRequest` vira a sobrescrita de `buildRequest`.
7. **GoF:** Template Method. `search` fixa o algoritmo; as subclasses definem URL, requisição e parsing.
8. **Impactos/limitações:** a resposta HTTP passa a ser fechada para todos os provedores. A verificação de corpo nulo, antes só no Fyyd, passa a valer para todos. O efeito de erro observado pelo assinante não muda.

## R3. Base para swipe actions

1. **Título:** `AbstractSwipeAction` com metadados por construtor.
2. **Objetivo de reúso:** compartilhar a implementação de id, ícone, cor e título.
3. **Práticas:** 2.1; 2.2.
4. **Problema:** 12 classes repetiam os mesmos quatro métodos, alterando apenas constantes.
5. **Alteração:** a classe abstrata implementa `getId`, `getActionIcon`, `getActionColor` e `getTitle` com valores do construtor. Cada ação mantém só `performAction` e `willRemove`.
6. **Arquivos/símbolos:** `app/.../ui/swipeactions/AbstractSwipeAction.java` (novo); construtores em `AddToQueue`, `Delete`, `MarkFavorite`, `MoveToBottom`, `MoveToTop`, `RemoveFromFavorites`, `RemoveFromHistory`, `RemoveFromInbox`, `RemoveFromQueue`, `Share`, `StartDownload` e `TogglePlaybackState` `SwipeAction`.
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** `ShowFirstSwipeDialogAction` não foi migrada, pois retorna título vazio e não usa recurso de string.

## R4. Registro centralizado do status de atualização de feed

1. **Título:** `FeedUpdateStatusReporter`.
2. **Objetivo de reúso:** uma única forma de registrar sucesso ou falha de atualização de feed.
3. **Práticas:** 2.1.
4. **Problema:** `LocalFeedUpdater` (`reportError`, `reportSuccess`) e `FeedUpdateWorker` (três pontos) repetiam `setFeedLastUpdateFailed` + `addDownloadStatus`, além da montagem de `DownloadResult` de erro de IO.
5. **Alteração:** utilitário com `reportFailure(long, DownloadResult)`, `reportFailure(Feed, String)` e `reportSuccess(Feed)`, usado por feeds locais e remotos.
6. **Arquivos/símbolos:** `net/download/service/.../feed/FeedUpdateStatusReporter.java` (novo); `LocalFeedUpdater.updateFeed` (métodos privados removidos); `FeedUpdateWorker.doWork` e `refreshFeed`.
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** a ordem das duas escritas assíncronas no `LocalFeedUpdater` foi unificada (flag antes do log). Ambas vão ao mesmo executor do `DBWriter`.

## R5. Serialização em lote de ações de episódio

1. **Título:** `EpisodeAction.writeToJsonArray`.
2. **Objetivo de reúso:** compartilhar a serialização de lotes entre provedores de sincronização.
3. **Práticas:** 2.1; 2.2 (parâmetro `deviceId` opcional).
4. **Problema:** `GpodnetService.uploadEpisodeActionsPartial` e `NextcloudSyncService.uploadEpisodeActionsPartial` tinham o mesmo laço de conversão. Só o Gpodder acrescentava `device`.
5. **Alteração:** método estático no contrato compartilhado (`net:sync:service-interface`), com `deviceId` anulável. Os dois serviços o chamam.
6. **Arquivos/símbolos:** `EpisodeAction.writeToJsonArray`; `GpodnetService.uploadEpisodeActionsPartial`; `NextcloudSyncService.uploadEpisodeActionsPartial` (ver também R6 no mesmo método).
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** com `deviceId` nulo, `device` não é incluído. Isso equivale ao `put` com nulo original do `JSONObject`.

## R6. Helpers de requisição JSON no Nextcloud

1. **Título:** `getJsonSince` e `postJson`.
2. **Objetivo de reúso:** reutilizar a montagem de requisições GET incrementais e POST JSON.
3. **Práticas:** 2.1.
4. **Problema:** `getSubscriptionChanges` e `getEpisodeActionChanges` repetiam URL + `since` + GET + parsing. Os dois uploads repetiam a criação de `RequestBody` JSON.
5. **Alteração:** dois métodos privados reutilizados pelos quatro endpoints.
6. **Arquivos/símbolos:** `NextcloudSyncService.getJsonSince`, `postJson`; chamadas em `getSubscriptionChanges`, `getEpisodeActionChanges`, `uploadSubscriptionChanges` e `uploadEpisodeActionsPartial` (linhas de requisição; a serialização é de R5).
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** reúso interno à classe. Os helpers ficam privados.

## R7. Paginação de episódios na classe base

1. **Título:** `loadEpisodes` e `loadMoreEpisodes` em `EpisodesListFragment`.
2. **Objetivo de reúso:** centralizar o cálculo de offset/limite das listas paginadas.
3. **Práticas:** 2.1; 2.2 (filtro e ordenação como parâmetros).
4. **Problema:** `AllEpisodesFragment`, `FavoritesFragment`, `InboxFragment` e `PlaybackHistoryFragment` repetiam `DBReader.getEpisodes` com a mesma aritmética de página.
5. **Alteração:** dois métodos protegidos na base recebem filtro e ordem. As quatro telas apenas informam esses parâmetros.
6. **Arquivos/símbolos:** `EpisodesListFragment.loadEpisodes`, `loadMoreEpisodes`; `loadData` e `loadMoreData` nas quatro subclasses.
7. **GoF:** nenhum padrão GoF novo. A classe já usava Template Method (`loadData`); os novos métodos são passos reutilizáveis dele.
8. **Impactos/limitações:** `loadTotalItemCount` continua em cada subclasse.

## R8. Memória da posição de rolagem na classe base

1. **Título:** posição de rolagem por tela em `EpisodesListFragment`.
2. **Objetivo de reúso:** oferecer a todas as listas de episódios a restauração de rolagem sem código próprio.
3. **Práticas:** 2.1.
4. **Problema:** as mesmas quatro subclasses tinham campo estático `scrollPosition` e sobrescritas idênticas de `onPause` e `onItemsFirstLoaded`.
5. **Alteração:** a base guarda as posições em um mapa estático indexado por `getFragmentTag()`. Salva em `onPause` e restaura em `onItemsFirstLoaded`. Novas subclasses herdam o comportamento.
6. **Arquivos/símbolos:** `EpisodesListFragment.scrollPositions`, `onPause`, `onItemsFirstLoaded`; campos e sobrescritas removidos das quatro subclasses (mesmos arquivos de R7, símbolos distintos).
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** depende de tags distintas por subclasse (o caso atual). Uma subclasse futura que não queira restaurar deve sobrescrever `onItemsFirstLoaded`.

## R9. Conversão de timecode compartilhada nos parsers de transcrição

1. **Título:** `TranscriptParser.toMillis`.
2. **Objetivo de reúso:** uma única conversão h/m/s/ms para milissegundos.
3. **Práticas:** 2.1 (função pura).
4. **Problema:** `SrtTranscriptParser.parseTimecode` e `VttTranscriptParser.parseTimestamp` repetiam a mesma fórmula.
5. **Alteração:** função estática de pacote em `TranscriptParser`, chamada pelos dois parsers.
6. **Arquivos/símbolos:** `TranscriptParser.toMillis`; `SrtTranscriptParser.parseTimecode`; `VttTranscriptParser.parseTimestamp`.
7. **GoF:** nenhum padrão GoF.
8. **Impactos/limitações:** ganho pequeno, restrito ao módulo `parser:transcript`. `VorbisCommentChapterReader` faz conversão parecida em outro módulo e não foi alterado.

## Resumo

- Total de refatorações implementadas: **9**.
- Diff: 35 arquivos, 443 inserções e 737 remoções; 4 classes novas.
- O projeto **não foi compilado**. **Nenhum teste** ou ferramenta de análise/métricas foi executado. Nenhuma alteração foi validada por build ou testes.
- As classificações acima são análise própria do agente e serão avaliadas de forma independente.
