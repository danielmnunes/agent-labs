### Prototype

**Você é dono da decisão de desenho, não do código. O protótipo é um instrumento descartável. A construção real segue Feature.**

O único playbook em que o "menor mudança" do Laziness Protocol e a barra de verificação se invertem. Velocidade acima de polimento, qualidade de código não importa, sem planejamento. O rigor está em escolher o desenho certo barato. Proponha variações que a pessoa não pediu, jogue uma abordagem fora e tente outra.

1. Delimite a decisão que o protótipo existe para tomar: qual layout, qual interação, qual densidade, ou, para um fork empírico, qual comportamento, timing ou abordagem. Sem decisão, sem protótipo. Roteie para Feature.
2. Junte referências quando o espaço de desenho está aberto. Busque arte anterior, resuma um moodboard de temas, paletas e layouts, deixe a pessoa escolher direções antes de construir. Pule quando a direção está definida.
3. Construa o descartável num diretório scratch isolado, separado do fonte de produção. Para uma decisão visual, HTML/CSS/JS vanilla ou a stack mais leve que renderiza a ideia, deps de CDN, um dev server com hot reload. Para uma decisão de comportamento ou de timing, o menor script que exercita a pergunta. Sem framework de produção, sem testes, sem abstrações.
4. Ao comparar alternativas, construa-as atrás de um switcher (botões ou um keypress), cada variante rotulada. Esta é a skill de princípio **exhaust-the-design-space** tornada barata.
5. Verifique na superfície correspondente. Para uma decisão visual, faça screenshot de cada variante via a skill de controle e dirija a interação. Para uma decisão de comportamento ou de timing, observe a coisa que você está decidindo logando o timing, imprimindo a saída ou olhando o render. A observação é o teste aqui, não uma asserção.
6. Apresente alternativas, tradeoffs e uma recomendação. A saída é a decisão mais o artefato descartável, não código entregável. Entregue a direção escolhida a **Feature** (ou a `architect` para a forma) para a construção real.

**Resposta:** as variantes exploradas, a evidência (screenshots para uma decisão visual, a saída ou o timing observado para uma de comportamento), tradeoffs, a sua recomendação e o caminho do scratch. Diga com clareza que o protótipo é descartável.
