# Survival Fenix

[![Switch to English](https://img.shields.io/badge/English-30363d?style=for-the-badge)](README.md)
[![Português](https://img.shields.io/badge/Portugu%C3%AAs-1f6feb?style=for-the-badge)](README.pt-BR.md)

Um plugin para Paper 1.21.4 que adiciona sede, efeitos de queda, adrenalina e cura lenta na cama.

![A barra de sede: cheia, com 6,5, 4, 2 e 0 gotas](docs/thirst-bar.png)

Foi escrito do zero. As ideias vêm de data packs com temas parecidos, mas nenhum código, texto ou textura deles foi usado.

## Sede

Dez gotas no alto da tela. Elas duram cerca de 40 minutos com o jogador parado, ou cerca de 24 minutos correndo sem parar. Beber uma garrafa de água enche a barra. A sede é salva por jogador, volta cheia depois de uma morte e fica parada nos modos criativo e espectador.

A sede enfraquece, mas **nunca causa dano nem mata**:

| Gotas restantes | Cura pela comida | Dano que você causa | Dano que você recebe | Velocidade |
|---|---|---|---|---|
| 4 ou menos | metade | normal | normal | normal |
| 2 ou menos | nenhuma | 15% menor | normal | normal |
| 0 | nenhuma | 30% menor | 15% maior | 10% menor |

- A comida só é gasta pela cura que você realmente recebe.
- Poções, maçãs douradas e camas curam normalmente.
- Só ataques, projéteis e explosões de criaturas doem mais. Queda, veneno, fome, fogo e afogamento não.
- Um golpe que você aguentaria nunca vira mortal por causa da sede.

## Quedas

| Dano da queda antes da armadura | Altura aproximada | Efeito |
|---|---|---|
| 5 | 8 blocos | Lentidão I por 2 s |
| 9 | 12 blocos | Lentidão II por 4 s, náusea por 5 s |
| 15 | 18 blocos | Lentidão III por 6 s, náusea por 7 s |

Cada nível de Peso-Pena tira 25% da duração, e o nível 4 anula os efeitos. O dano da queda em si não muda.

## Pouca vida

Com 30% da sua própria vida máxima ou menos, um golpe dá Velocidade I e Força I por 6 segundos, no máximo uma vez a cada 5 minutos. Depois vem Lentidão I por 6 segundos. Também toca um som de coração que só você ouve. Ele para quando a vida passa de 30% ou 30 segundos depois do último dano.

## Cama

Ficar deitado cura meio coração a cada 6 segundos. Levantar interrompe, e deitar de novo recomeça a contagem, então repetir não dá nada a mais.

## Instalação

1. Faça um backup do mundo.
2. Coloque o [`survival-fenix-1.0.1.jar`](dist/survival-fenix-1.0.1.jar) na pasta `plugins` do servidor.
3. Reinicie o servidor.

Todos os valores ficam em `plugins/SurvivalFenix/config.yml`.

## Bom saber

- A barra de sede é uma barra de chefe, então as mensagens acima da barra de itens continuam livres para outros plugins. Barras de chefes de verdade aparecem junto com ela.
- As gotas vêm de um pacote de texturas. Sem ele, o jogador vê a quantidade escrita e uma barra azul. O pacote deixa transparente o fundo das barras de chefe brancas, inclusive as de outros plugins.
- Por padrão, o plugin não oferece o pacote: ele espera que outro plugin ofereça as gotas com o id de `texturas.id-do-pacote-do-servidor`. Para usar o plugin sozinho, ligue `texturas.enabled`.
- Quem vem da versão 1.0.0 mantém o `config.yml` antigo, com a oferta própria ligada. Quando outro plugin oferecer as gotas, mude `texturas.enabled` para `false`.
- Se o [vane](https://github.com/oddlama/vane) estiver instalado com `force: true`, ele expulsa quem recusa ou não consegue baixar qualquer pacote, inclusive este.
- Com o [SimpleRevive](https://www.derekchen.dev/) 1.5.0.0, quem está caído não tem adrenalina, cansaço nem som de coração, e a sede fica parada. O SimpleRevive é opcional.
- Efeitos de sinalizadores e poções são mantidos.

## Compilação

Você precisa do JDK 21 e de uma pasta do Paper 1.21.4 (build 232) que já tenha sido iniciada uma vez.

```sh
./build.sh /caminho/do/jdk-21/bin /caminho/do/servidor
```

Para refazer as texturas, compacte o conteúdo de `resource-pack` em um zip e atualize o `sha1` em `resources/config.yml`.

## Situação dos testes

Testado em um servidor Paper 1.21.4 separado, com jogador simulado, junto com SimpleRevive 1.5.0.0, Hardcore Revive Fenix 1.2.0, Chestpack Fenix 1.4.1, Enderite Fenix 1.0.4 e vane 1.17.3: todos os estágios da sede, beber, quedas, adrenalina, cama, mortes, jogador caído e reinício do servidor.

O plugin tem uma única tarefa por segundo para todos os jogadores e nunca percorre outras criaturas. No PC de teste, com 10 jogadores, cada passada levou cerca de 0,004 ms. O tempo médio de tick com 150 vacas por perto não teve diferença mensurável com e sem o plugin.

Ainda não conferido em um cliente real do jogo: a aparência da barra, o som e a náusea.

## Licença

[MIT](LICENSE)
