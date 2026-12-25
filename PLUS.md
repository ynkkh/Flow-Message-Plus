# Flow Message Plus

Experimentele Android-versie met een gecombineerde inbox. Het pakket
`com.axeon.flowmessage.combined` kan naast de originele app staan.
Android gebruikt maar één standaard-sms-app tegelijk. Kies Flow Message Plus
voor de sms-functies. Je kunt later terugschakelen.

## Ingebruikname

1. Laat WhatsApp geïnstalleerd en schakel de berichtmeldingen in.
2. Open in het hoofdtabblad van Flow Message Plus het filter WhatsApp.
3. Kies **Meldingstoegang beheren** en geef Flow Message Plus toegang als
   je akkoord gaat met de brede Android-machtiging.
4. Ontvang een tekstbericht van een testcontact. Controleer Alle, SMS en WhatsApp.
   Tik op de WhatsApp-melding voor een snel antwoord als WhatsApp dit ondersteunt.
5. Veeg de melding weg en controleer of ze uit de inbox verdwijnt.
   Trek de meldingstoegang in om de koppeling uit te schakelen.

## Bereik en privacy

Android geeft een meldingslezer toegang tot meldingen van alle apps.
Deze uitbreiding verwerkt alleen berichtmeldingen van com.whatsapp in
hetzelfde profiel. De previews staan alleen in het geheugen. Een antwoord
gaat via de antwoordactie van WhatsApp. De app kan aflevering niet bevestigen.
De sms-chatvergrendeling geldt niet voor WhatsApp-voorbeelden.

Er is geen import van geschiedenis, geen synchronisatie van verzonden berichten
en geen ondersteuning voor nieuwe WhatsApp-chats of bijlagen. Meldingen kunnen
gegroepeerd, verborgen of afwezig zijn. Zoeken, datumfilters, selectie en andere
categorieën werken alleen op sms/mms. De oorspronkelijke README en PRIVACY.md
beschrijven de basisapp. Zie README voor de bouwinstructies.

## Testversie 2

Open het filter WhatsApp en tik op **Opnieuw uitlezen** terwijl de melding
in de Android-meldingenlijst staat. De tellers bevatten geen berichttekst.

- **Actief** telt de meldingen van com.whatsapp die Android beschikbaar stelt.
- **Getoond** telt de rijen, inclusief een eventuele samenvatting als er geen
  leesbare afzonderlijke meldingen in dezelfde groep staan.
- **Updates** telt nieuwe en bijgewerkte meldingen sinds de service is gestart.
  **Verwijderd** telt de verwijderingen. Deze cijfers zijn geen berichtentelling.
- **Overgeslagen** omvat onder meer oproepen, voortgang en onleesbare meldingen.
  **Ander profiel** wordt alleen geteld als Android de melding doorgeeft.

WhatsApp Business heeft een andere pakketnaam en blijft uitgesloten.
De verruimde herkenning kan ook andere WhatsApp-meldingen met tekst tonen.
