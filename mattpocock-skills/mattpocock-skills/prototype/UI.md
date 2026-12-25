# Protótipo de UI

Gere **várias variantes de UI radicalmente diferentes** em uma única rota, alternáveis a partir de uma barra flutuante inferior. O usuário alterna entre variantes no navegador, escolhe uma (ou rouba pedaços de cada uma), depois joga o resto fora.

Se a pergunta for sobre lógica/estado em vez de como algo parece, este é o ramo errado. Use [LOGIC.md](LOGIC.md).

## Quando esta é a forma certa

- "Como esta page deveria parecer?"
- "Quero ver algumas opções para este dashboard antes de me comprometer."
- "Experimente um layout diferente para a tela de configurações."
- Qualquer momento em que o usuário gastaria um dia escolhendo entre três mockups vagos na cabeça.

## Duas subformas: prefira fortemente a subforma A

Um protótipo de UI é muito mais fácil de julgar quando está **encostado no resto do app**: header real, sidebar real, dados reais, densidade real. Uma rota descartável sozinha é um vácuo: cada variante parece boa isoladamente. Use a subforma A por padrão sempre que houver uma page existente plausível para hospedar as variantes. Recorra à subforma B apenas se o protótipo genuinamente não tiver um lar próximo.

### Subforma A: ajuste a uma page existente (preferida)

A rota já existe. As variantes são renderizadas **na mesma rota**, controladas por um parâmetro de busca `?variant=` na URL. O fetching de dados existente, os params e o auth permanecem. Apenas a renderização troca. Este é o padrão; escolha-o, a menos que haja um motivo específico para não escolher.

Se o protótipo é para algo que ainda não tem uma page, mas *naturalmente viveria dentro de uma* (uma nova seção do dashboard, um novo card na tela de configurações, um novo passo em um fluxo existente), ainda é subforma A. Monte as variantes dentro da page hospedeira.

### Subforma B: uma nova page (último recurso)

Use isto apenas quando aquilo que está sendo prototipado genuinamente não tem uma page existente dentro da qual viver (ex.: uma superfície de nível superior inteiramente nova, ou um fluxo que não pode ser embutido em nenhum lugar sensato).

Crie uma **rota descartável** seguindo qualquer convenção de roteamento que o projeto já use. Não invente uma nova estrutura de nível superior. Nomeie-a de forma que seja obviamente um protótipo (ex.: inclua a palavra `prototype` no caminho ou no nome do arquivo). Mesmo padrão `?variant=`.

Antes de se comprometer com a subforma B, verifique com bom senso: realmente não há nenhuma page existente na qual isto poderia ser embutido? Uma rota vazia esconde problemas de design que uma populada exporia.

Nas duas subformas, a barra flutuante inferior é idêntica.

## Processo

### 1. Declare a pergunta e escolha N

Use **3 variantes** por padrão. Mais do que 5 deixa de ser radicalmente diferente e vira ruído, então limite aí.

Escreva o plano em uma linha, na localização do protótipo ou em um comentário no topo do arquivo:

> "Três variantes da page de configurações, alternáveis via `?variant=`, na rota existente `/settings`."

Isso funciona esteja o usuário aqui para contestar ou não.

### 2. Gere variantes radicalmente diferentes

Rascunhe cada variante. Segure cada uma em conformidade com:

- O propósito da page e os dados aos quais ela tem acesso.
- A biblioteca de components / sistema de estilo do projeto (TailwindCSS, shadcn, MUI, CSS simples, qualquer que seja).
- Um nome claro de component exportado, ex.: `VariantA`, `VariantB`, `VariantC`.

As variantes devem ser **estruturalmente diferentes**: layout diferente, hierarquia de informação diferente, affordance primária diferente, não apenas cores diferentes. Três grades de cards levemente ajustadas não são um protótipo de UI, são papel de parede. Se dois rascunhos saírem similares demais, refaça um deles com orientação explícita de "não use uma grade de cards".

### 3. Ligue-as entre si

Crie um único componente switcher na rota:

```tsx
// pseudo-code, adapt to the project's framework
const variant = searchParams.get('variant') ?? 'A';
return (
  <>
    {variant === 'A' && <VariantA {...data} />}
    {variant === 'B' && <VariantB {...data} />}
    {variant === 'C' && <VariantC {...data} />}
    <PrototypeSwitcher variants={['A','B','C']} current={variant} />
  </>
);
```

Para a subforma A (page existente): mantenha todo o fetching de dados existente acima do switcher; apenas a subárvore renderizada muda por variante.

Para a subforma B (nova page): a rota descartável em `/prototype/<name>` monta o mesmo switcher.

### 4. Construa o switcher flutuante

Uma pequena barra fixa na parte inferior-central da tela com três partes:

- **Seta para a esquerda**: cicla para a variante anterior (envolve).
- **Rótulo da variante**: mostra a chave da variante atual e, se a variante exportar um nome, esse nome também. ex.: `B (Sidebar layout)`.
- **Seta para a direita**: cicla para frente (envolve).

Comportamento:

- Clicar em uma seta atualiza o parâmetro de busca da URL (use o router do framework, ex.: `router.replace` no Next, `navigate` no React Router, etc.) para que a variante seja compartilhável e estável ao recarregar.
- Teclado: as teclas de seta `←` e `→` também ciclam. Não intercepte as teclas de seta quando um `<input>`, `<textarea>` ou `[contenteditable]` estiver focado.
- Visualmente distinto da page (ex.: pill de alto contraste, sombra sutil) para que seja obviamente não parte do design sendo avaliado.
- Oculto em builds de produção: controle por `process.env.NODE_ENV !== 'production'` ou uma verificação equivalente, para que um merge perdido de protótipo não envie a barra aos usuários.

Coloque o switcher em um único componente compartilhado para que as duas subformas possam reutilizá-lo. Coloque-o onde a UI compartilhada vive no projeto.

### 5. Entregue

Mostre a URL (e as chaves `?variant=`). O usuário vai alternar quando chegar a isso. O feedback interessante geralmente é **"eu quero o header de B com a sidebar de C"**, que é o design real que ele quer.

### 6. Capture a resposta e limpe

Uma vez que uma variante venceu, capture a resposta (qual variante e por quê), depois capture o protótipo do jeito que a [SKILL](SKILL.md) descreve. Incorpore a vencedora ao código real e mova o restante para a branch descartável, não para a main:

- **Subforma A**: incorpore a vencedora à page existente; descarte as variantes perdedoras e o switcher da main.
- **Subforma B**: promova a variante vencedora a uma rota real; descarte a rota descartável e o switcher da main.

O conjunto completo de variantes é a fonte primária, então ele vai para a branch descartável, não para o lixo, já que components de variante e o switcher deixados na branch main apodrecem rápido e confundem o próximo leitor.

## Anti-padrões

- **Variantes que diferem apenas em cor ou texto.** Isso é um ajuste, não um protótipo. Variantes reais discordam sobre estrutura.
- **Compartilhar código demais entre variantes.** Um `<Header>` compartilhado é ok; um `<Layout>` compartilhado derrota o ponto. Cada variante deve ser livre para jogar fora o layout.
- **Ligar variantes a mutações reais.** Protótipos somente leitura são ok. Se uma variante precisar mutar, aponte-a para um stub: a pergunta é "como isso deveria parecer", não "o backend funciona".
- **Promover o protótipo diretamente a produção.** O código da variante foi escrito sob restrições de protótipo (sem testes, tratamento mínimo de erros). Reescreva-o adequadamente quando você o incorporar.
