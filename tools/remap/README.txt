Перевод исходников MoreVisuals с Yarn на Mojang (запускается на GitHub Actions).

1. Скопируй из архива MoreVisuals папку  src/main  в  tools/remap/src/main
   (получится tools/remap/src/main/java/ru/morevisuals/... и tools/remap/src/main/resources/...).
   В tools/remap/src/main/resources/META-INF/jars/ удали оба jar.
2. Закоммить. Зайди в Actions -> "Remap MoreVisuals (Yarn to Mojang)" -> Run workflow.
3. Когда закончится, скачай артефакт "mv-mojmap" и пришли его в чат.
