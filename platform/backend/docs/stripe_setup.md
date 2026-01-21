# Stripe setup


## Disable stripe during DEVELOPMENT
To disable stripe during development, add the following to your .env file:
```env
PAYMENT_PROVIDER_ENABLED=disabled
```


## Secrets
Add following to .env file
```env
STRIPE_SECRET_KEY=sk_test_xxxxxxxxxxxxxxxxxxxxx
```

## Disable payment provider
For **development purposes**, you can disable the payment provider by adding the following to your .env file:
```env
PAYMENT_PROVIDER_ENABLED=disabled
```

## Webhook Configuration Development
> Documentation: https://docs.stripe.com/webhooks

#### 1. Install stripe cli:
Install stripe cli:
https://docs.stripe.com/stripe-cli/install

#### 2. Login to stripe in cli
Login to stripe
```bash
stripe login --interactive --api-key sk_test_12345...
```
Example output:
```
jirivansteen@MacBookPro ~ % stripe login --interactive
Enter your API key: 
Your API key is: sk_test_***********************************************************************************************VNm4
How would you like to identify this device in the Stripe Dashboard? [default: MacBookPro.localdomain] 
> Done! The Stripe CLI is configured for your account with account id acct_1SMs8QEXoiAjDOcu
```

#### 3 Forward events to localhost

Because our site is running on localhost, we need to forward webhook events from stripe to our local machine.

> This step is whay you always need to do when developing locally with stripe webhooks.

```bash
stripe listen --forward-to localhost:8080/api/webhooks/stripe
```

Example output
```sql
jirivansteen@MacBookPro ~ % stripe listen --forward-to localhost:8080/api/webhooks/stripe
> Ready! You are using Stripe API Version [2025-09-30.clover]. Your webhook signing secret is whsec_d6d0cf573f156a0a7345af91de98edb6b99893112d4c2633fce537480d9cef62 (^C to quit)
```

Add the **signing secret** u received to your environment variables like we did before:
```
STRIPE_WEBHOOK_SECRET=whsec_YOUR_SIGNING_SECRET
```

> Note: the signing secret is normally the same if u restart the stripe listen command, but it can change sometimes.

## Webhook configuration Production
Create a webhook endpoint in Stripe Dashboard
Stripe Dashboard → Developers → Webhooks → Add endpoint
with the deployed URL, for example `stoom.app/api/webhooks/stripe`
Stripe generates a permanent signing secret that you need to add to your production environment variables:
```
STRIPE_WEBHOOK_SECRET=whsec_YOUR_SIGNING_SECRET
```


## 3. Usage
Use following test card details when testing payments:

- Visa: 4242 4242 4242 4242
- Exp: any future date
- CVC: any 3 digits

