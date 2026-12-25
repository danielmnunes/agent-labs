---
name: unslop
description: Corte marcas de IA de qualquer texto.
disable-model-invocation: true
---

# Unslop

Edite o texto para remover padrões de IA. Vasculhe os padrões abaixo e depois reescreva. Preserve o sentido e acompanhe o tom pretendido.

Os números das regras são ids estáveis que outras skills citam. Uma regra removida deixa um buraco.

3. Sem frases finais em "-ing" que não acrescentam fato ("highlighting...", "ensuring...").
5. Sem atribuições vagas ("experts believe"). Nomeie a fonte ou apague.
7. Sem vocabulário de IA: additionally, crucial, delve, enhance, foster, landscape, pivotal, showcase, testament, underscore, vibrant.
8. Diga "é" ou "tem", não "serve como", "se destaca como", "ostenta", "apresenta". Em inglês, diga "is" ou "has", não "serves as", "stands as", "boasts", "features".
9. Sem "não só X, mas Y" e sem "not just X, but Y". Diga o ponto.
10. Não force ideias em trios.
11. Um nome por coisa. Repita-o.
12. Sem "de X a Y" ou "from X to Y" a menos que X e Y estejam numa escala real.
13. Sem travessão, sem meia-risca e sem hífen usado como travessão, e sem parênteses no lugar deles. Use ponto ou vírgula.
14. Dois-pontos vão antes de uma lista ou de um exemplo, nunca no meio da frase como conector.
15. Não negrite todo nome próprio ou sigla.
16. Sem rótulo em negrito e dois-pontos que repetem a linha ("**Performance:** Performance improved..."). Um gancho em negrito que termina em ponto e acrescenta detalhe novo está bem.
17. Títulos em sentence case.
18. Sem emojis decorativos.
19. Aspas retas.
20. Sem frases de chatbot ("Espero que ajude!", "I hope this helps!", "Me avise se...", "Let me know if...").
22. Sem aberturas de elogio ou concordância. Responda direto.
23. Corte enchimento. "A fim de" vira "para". "In order to" vira "to". Apague "é importante notar que" e "it is important to note that".
24. No máximo uma ressalva: "pode" ou "may".
25. Sem conclusões genéricas. Declare planos ou fatos específicos.
26. Sem substantivos de metáfora abstrata: substrate, wedge, vector, nexus, primitive, harness, surface, scaffolding, paradigm, ratchet, north star, flywheel. Use a palavra concreta.
27. Diga o que faz, não como se sente. Nomeie o mecanismo ou o número. Corte uma frase que poderia aparecer igual na documentação de outro projeto.
28. Uma ideia por frase. Divida a frase que a pessoa precisa reler.
29. Voz ativa. Nomeie o ator, a menos que seja desconhecido ou não importe.
30. Corte advérbios ou use um verbo mais forte. Dê o número.
31. Use a palavra simples: "usar", não "utilizar" ou "alavancar". Em inglês, "use", não "utilize" ou "leverage".
32. Sem metáfora, aforismo, código personificado ou verbo figurado onde existe uma frase literal.
33. Escreva frases inteiras, com artigos e verbos. Soletre setas e abreviações.
