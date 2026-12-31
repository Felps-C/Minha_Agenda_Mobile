# Minha Agenda (Android, Java)

App de agenda de uso próprio: calendário com anotações coloridas e abas de Autocuidado,
Acadêmicas e Entretenimento. Os dados ficam só no celular.

## Como abrir e rodar

1. Extraia o .zip em uma pasta.
2. No Android Studio: **File > Open** e escolha a pasta `MinhaAgenda`.
3. Espere o **Gradle Sync** terminar (na primeira vez baixa as dependências, precisa de internet).
4. Ligue o celular:
   - **Cabo:** ative as *Opções do desenvolvedor* e a *Depuração USB* no celular, conecte o cabo e aceite a permissão.
   - **Wi-Fi:** em *Opções do desenvolvedor* ative *Depuração sem fio* e use **Device Manager > Pair Devices Using Wi-Fi**.
5. Escolha o celular na barra de cima e clique em **Run** (triângulo verde).

## Etapas

- [x] 1. Base: tema roxo, barra superior, menu lateral e navegação
- [x] 2. Banco de dados local (Room)
- [x] 3. Calendário e anotações
- [x] 4. Autocuidado (remédios)
- [x] 5. Notificações de remédio e "Lembrar-me" das anotações
- [x] 6. Acadêmicas
- [x] 7. Entretenimento

## Como testar os lembretes

Aceite a permissão de notificações ao abrir o app. Depois:

1. Cadastre um remédio para daqui a 2 minutos, com "insistir" a cada 5 min, e feche o app.
2. Confira o aviso, a repetição, o **Lembrar em 10 min** e o **Já tomei**.
3. Repita reiniciando o celular antes do horário (desbloqueie depois de ligar).
4. Deixe um teste para várias horas depois, com a tela apagada.

Em alguns celulares (Xiaomi, Samsung, Motorola etc.) é preciso liberar o app da economia de bateria.
Não use "Forçar parada": isso apaga os alarmes até o app ser aberto de novo.
A repetição para 12 horas depois do horário previsto.

## Capivara da barra lateral

No Figma, selecione a capivara, exporte em PNG (3x) e salve como
`app/src/main/res/drawable-nodpi/capivara.png`. O app mostra a imagem automaticamente.
