# Política de Privacidade — MashForge

**Data de Vigência:** 27 de dezembro de 2026
**Pacote:** `com.northfield.mashforge`
**Desenvolvedor:** Northfield Software LTD (Maani Singh)
**Endereço Registrado:** 89 Queens Head Road, Birmingham, Reino Unido
**Contato de Suporte e Privacidade:** `maanindersinghsidhu@gmail.com`

---

## 1. Arquitetura 100% Offline e Garantia Sem Rastreamento

O MashForge foi projetado para que cada recurso principal de química da água, temperatura de brassagem, amargor e cor de fervura, ABV por refratômetro, receitas e temporizadores funcione **100% offline** sem barreiras de cadastro, sem SDKs de publicidade de terceiros e sem SDKs de análise de comportamento ou rastreamento de erros.

## 2. Dados Armazenados Localmente no seu Dispositivo

Todas as receitas, perfis de água municipal personalizados, registros de lotes, preferências de unidades e estado ativo do temporizador de brassagem são armazenados localmente no seu dispositivo dentro do armazenamento criptografado pelo sistema operacional (banco de dados SQLite `Room` e preferências `DataStore`). Desinstalar o aplicativo ou limpar o armazenamento remove permanentemente os dados locais, a menos que você decida ativar a Sincronização em Nuvem.

## 3. Recursos Opcionais sob o seu Controle

- **Login opcional com Google e Sincronização no Cloud Firestore (Pro):** Se você optar por fazer login com o Google Credential Manager, a autenticação é restrita ao tenant isolado de Identity Platform do MashForge e armazenada em nosso banco de dados Cloud Firestore (`mash-forge`) estritamente sob o seu ID de usuário (`uid`) para fazer backup e sincronizar suas receitas entre seus dispositivos. Você pode sair a qualquer momento em **Configurações e Sincronização** ou solicitar a exclusão de registros na nuvem via `maanindersinghsidhu@gmail.com`.
- **Scanner IA opcional de Água e Maltes (Pro):** Quando você envia explicitamente texto de relatório colado ou seleciona uma imagem no scanner de água, esse conteúdo é enviado transitoriamente via Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para retornar dados estruturados de íons e grãos. O MashForge não vende nem retém fotos enviadas para treinamento de modelos fora dos termos da API do Google Cloud.
- **Google Play Billing:** Assinaturas e entitlements Pro vitalícios são processados diretamente pela biblioteca Google Play Billing Library v8. O MashForge nunca acessa ou armazena detalhes de cartões de pagamento.
- **Permissões:** Apenas `POST_NOTIFICATIONS` (prompt opcional no Android 13+ ao iniciar um temporizador de brassagem) é solicitado para manter visíveis as pausas de mostragem e contagens regressivas de lúpulo enquanto você braúna.

## 4. Exclusão de Dados e Contato

Para exportar, revisar ou excluir seus dados de brassagem sincronizados na nuvem, envie um e-mail para `maanindersinghsidhu@gmail.com` com o e-mail da sua conta Google ou o identificador de usuário conectado.
