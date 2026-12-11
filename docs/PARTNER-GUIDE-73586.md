# Guide for the partner application (Bhavika, 73586)

Your application is a separate project in **your own new GitHub repository**
(for example `cross-app-shop-73586`) on the `vistula-team-project-73586` account.
Choose any products you like (e.g. electronics or stationery) and any stack – Spring Boot is
recommended because it is what we used in the labs.

## What your application needs

1. **Web page** with two sections:
   - **Our products** – from your own database, with add / edit / delete (CRUD).
   - **External supplier products** – fetched by your backend from the Bookshop:
     `https://cross-app-bookshop-72865.onrender.com/api/products`
2. **Your own database** (e.g. your own free Supabase project or a separate schema). Never connect to the Bookshop's database.
3. **`GET /api/products`** returning **only your own products** in the shared format – see [API-CONTRACT.md](API-CONTRACT.md).
   Use `"supplier": "Partner shop 73586"` (or your shop's name) and `"currency": "PLN"`.
4. **Backend-to-backend call** to the Bookshop's `/api/products` with a timeout (about 15 s, Render's free plan
   needs time to wake up). If the call fails, show a message like "Partner temporarily unavailable" and keep
   the rest of the page working.
5. **Public deployment** (e.g. Render free web service).
6. **README** with: both student IDs, a description, both deployed URLs, the Bookshop's GitHub repo,
   API docs with JSON examples, an architecture diagram, how to run it locally, screenshots of both sections.

## Steps

1. Create the repo and build the app.
2. Deploy it and check `https://<your-app>/api/products` in the browser.
3. Send Maist your public URL – it will be set as `PARTNER_API_URL` on the Bookshop, so its
   "External supplier products" section shows your products.
4. In Platon submit: your repo URL, your app URL, and the Bookshop's URL
   `https://cross-app-bookshop-72865.onrender.com`.

A reference implementation of the same pattern is in this repository
(`PartnerClient`, `ExternalProductService`, `ProductController`) – feel free to read it, but write and
understand your own code: the individual defence is without AI.
