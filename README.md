# Minha Agenda 📅

Aplicativo Android de agenda pessoal, feito em Java. Reúne anotações, remédios, atividades acadêmicas e lazer em um só lugar. Os dados ficam salvos no próprio celular, sem conta e sem servidor.

> **Versão de teste.** Os lembretes ainda estão sendo validados. Não use o app como único aviso de um remédio importante.

## Funcionalidades

**Calendário**
- Anotações coloridas por tipo: Trabalho, Evento, Autocuidado, Acadêmico e Entretenimento
- Lembrete opcional na data e hora marcadas

**Autocuidado**
- Cadastro de remédios com dose, horários e dias da semana
- Aviso que se repete até a confirmação (por até 12 horas)
- Botões **Já tomei** e **Lembrar em 10 min** na notificação

**Acadêmicas**
- Atividades com matéria, data de entrega e partes para marcar
- Aviso antes da entrega: 1 hora, 3 horas, 1 dia ou 2 dias

**Entretenimento**
- Listas de filmes, séries, jogos e livros, com ou sem data
- Marcação de itens concluídos

## Como instalar

1. No celular, abra a [versão mais recente](https://github.com/Felps-C/Minha_Agenda_Mobile/releases/latest).
2. Em **Assets**, baixe o arquivo `.apk`.
3. Abra o arquivo e permita a instalação por essa fonte. O Play Protect pode mostrar um aviso.
4. Ao abrir o app, aceite a permissão de notificações.

Requer Android 7.0 ou mais novo.

Para os lembretes funcionarem bem:
- Em alguns celulares (Xiaomi, Samsung, Motorola etc.), libere o app da economia de bateria.
- Não use **Forçar parada**, pois isso apaga os alarmes até o app ser aberto de novo.
- Depois de reiniciar o celular, desbloqueie a tela para os alarmes serem marcados novamente.

## Como rodar o código

```bash
git clone https://github.com/Felps-C/Minha_Agenda_Mobile.git
```

1. No Android Studio, vá em **File > Open** e escolha a pasta clonada.
2. Espere o **Gradle Sync** terminar.
3. Escolha um emulador ou celular e clique em **Run**.

## Tecnologias

- Java 17
- Android SDK (mínimo 24, alvo 34)
- Room, para o banco de dados local
- Material Components
- AlarmManager e notificações do Android

## Próximos passos

- [ ] Repetir anotações (diário, semanal e mensal)
- [ ] Testar os lembretes em mais aparelhos

## Créditos

- Fonte [Inter](https://github.com/rsms/inter), sob a licença SIL Open Font License
- Ícones baseados no [Lucide](https://lucide.dev)
- Protótipo desenhado no Figma
