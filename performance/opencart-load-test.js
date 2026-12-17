import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Trend } from 'k6/metrics';

const BASE_URL = (__ENV.BASE_URL || 'http://localhost/opencart').replace(/\/$/, '');
const TEST_MODE = (__ENV.TEST_MODE || 'load').toLowerCase();
const INCLUDE_ORDER = __ENV.INCLUDE_ORDER === 'true';
const SEARCH_QUERY = __ENV.SEARCH_QUERY || 'iPhone';
const PRODUCT_ID = __ENV.PRODUCT_ID || '40';

if (!BASE_URL.startsWith('http://localhost') && !BASE_URL.startsWith('http://127.0.0.1')) {
  throw new Error(`Refusing to run k6 load test against non-local URL: ${BASE_URL}`);
}

const step01Home = new Trend('step_01_home', true);
const step02Search = new Trend('step_02_search', true);
const step03Product = new Trend('step_03_product', true);
const step04LoginGet = new Trend('step_04_login_get', true);
const step04LoginPost = new Trend('step_04_login_post', true);
const step04AccountGet = new Trend('step_04_account_get', true);
const step05AddToCart = new Trend('step_05_add_to_cart', true);
const step06ViewCart = new Trend('step_06_view_cart', true);

export const options = TEST_MODE === 'smoke'
  ? {
      setupTimeout: '120s',
      vus: 1,
      iterations: 3,
      thresholds: {
        http_req_duration: ['p(95)<2000'],
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
      },
    }
  : {
      setupTimeout: '120s',
      stages: [
        { duration: '15s', target: 10 },
        { duration: '20s', target: 20 },
        { duration: '20s', target: 20 },
        { duration: '10s', target: 0 },
      ],
      thresholds: {
        http_req_duration: ['p(95)<2000'],
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
      },
    };

function extractToken(html, paramName) {
  const regex = new RegExp(`${paramName}=([a-zA-Z0-9]+)`);
  const match = html.match(regex);
  return match ? match[1] : null;
}

function parseJsonSafe(res) {
  try {
    return res.json();
  } catch (e) {
    return null;
  }
}

export function setup() {
  const poolSize = TEST_MODE === 'smoke' ? 1 : 20;
  const users = [];
  const runStamp = Date.now();
  const dummyPassword = `K6Dummy!${runStamp % 100000}`;

  for (let i = 0; i < poolSize; i++) {
    const email = `k6_perf_${runStamp}_${i}@example.com`;

    const regPageRes = http.get(`${BASE_URL}/index.php?route=account/register&language=en-gb`);
    const regToken = extractToken(regPageRes.body || '', 'register_token');
    if (regPageRes.status !== 200 || !regToken) {
      throw new Error(`Setup failed: could not load register_token (status=${regPageRes.status})`);
    }

    const regSubmitRes = http.post(
      `${BASE_URL}/index.php?route=account/register.register&language=en-gb&register_token=${regToken}`,
      {
        firstname: 'K6Perf',
        lastname: `User${i}`,
        email: email,
        password: dummyPassword,
        agree: '1',
      },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );

    const regJson = parseJsonSafe(regSubmitRes);
    if (regSubmitRes.status !== 200 || !regJson || !regJson.redirect || !regJson.redirect.includes('account/success')) {
      throw new Error(`Setup failed registering ${email}: status=${regSubmitRes.status}, body=${regSubmitRes.body}`);
    }

    // Clear session before registering the next dummy user
    http.get(`${BASE_URL}/index.php?route=account/logout&language=en-gb`);
    users.push({ email, password: dummyPassword });
  }

  return { users };
}

function placeCodOrderOptional() {
  group('07_Order_Placement_Optional', () => {
    const checkoutRes = http.get(`${BASE_URL}/index.php?route=checkout/checkout&language=en-gb`);
    check(checkoutRes, {
      'optional checkout page 200 & loaded': (r) =>
        r.status === 200 && r.body.includes('Checkout'),
    });

    const addrRes = http.post(
      `${BASE_URL}/index.php?route=checkout/shipping_address.save&language=en-gb`,
      {
        firstname: 'K6Perf',
        lastname: 'Order',
        company: '',
        address_1: '100 Load Test Way',
        address_2: '',
        city: 'Austin',
        postcode: '78701',
        country_id: '223',
        zone_id: '3669',
      },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    const addrJson = parseJsonSafe(addrRes);
    check(addrRes, {
      'optional checkout address saved': (r) => r.status === 200 && addrJson && !!addrJson.success,
    });

    http.get(`${BASE_URL}/index.php?route=checkout/shipping_method.quote&language=en-gb`);
    const shipRes = http.post(
      `${BASE_URL}/index.php?route=checkout/shipping_method.save&language=en-gb`,
      { shipping_method: 'flat.flat' },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    const shipJson = parseJsonSafe(shipRes);
    check(shipRes, {
      'optional shipping saved': (r) => r.status === 200 && shipJson && !!shipJson.success,
    });

    http.get(`${BASE_URL}/index.php?route=checkout/payment_method.getMethods&language=en-gb`);
    const payRes = http.post(
      `${BASE_URL}/index.php?route=checkout/payment_method.save&language=en-gb`,
      { payment_method: 'cod.cod' },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    const payJson = parseJsonSafe(payRes);
    check(payRes, {
      'optional COD payment saved': (r) => r.status === 200 && payJson && !!payJson.success,
    });

    http.post(
      `${BASE_URL}/index.php?route=checkout/payment_method.agree&language=en-gb`,
      { agree: '1' },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );

    const confirmRes = http.get(`${BASE_URL}/index.php?route=checkout/confirm.confirm&language=en-gb`);
    check(confirmRes, {
      'optional confirm summary loaded': (r) => r.status === 200 && r.body.includes('button-confirm'),
    });

    const codConfirmRes = http.get(
      `${BASE_URL}/index.php?route=extension/opencart/payment/cod.confirm&language=en-gb`,
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    const codJson = parseJsonSafe(codConfirmRes);
    check(codConfirmRes, {
      'optional COD order confirmed': (r) =>
        r.status === 200 && codJson && codJson.redirect && codJson.redirect.includes('checkout/success'),
    });
  });
}

export default function (data) {
  const user = data.users[(__VU - 1) % data.users.length];
  const jar = http.cookieJar();
  let customerToken = null;

  group('01_Home', () => {
    const res = http.get(`${BASE_URL}/index.php?route=common/home&language=en-gb`);
    step01Home.add(res.timings.duration);
    const cookies = jar.cookiesForURL(BASE_URL);
    check(res, {
      'home status 200': (r) => r.status === 200,
      'home contains store branding & featured': (r) =>
        r.body.includes('Your Store') && r.body.includes('Featured'),
      'session cookie OCSESSID issued': () =>
        Array.isArray(cookies.OCSESSID) && cookies.OCSESSID.length > 0,
    });
  });

  sleep(0.3);

  group('02_Search', () => {
    const res = http.get(
      `${BASE_URL}/index.php?route=product/search&language=en-gb&search=${encodeURIComponent(SEARCH_QUERY)}`
    );
    step02Search.add(res.timings.duration);
    check(res, {
      'search status 200': (r) => r.status === 200,
      'search shows matching product': (r) =>
        r.body.includes(`Search - ${SEARCH_QUERY}`) && r.body.includes(`product_id=${PRODUCT_ID}`),
    });
  });

  sleep(0.3);

  group('03_Product', () => {
    const res = http.get(
      `${BASE_URL}/index.php?route=product/product&language=en-gb&product_id=${PRODUCT_ID}`
    );
    step03Product.add(res.timings.duration);
    check(res, {
      'product status 200': (r) => r.status === 200,
      'product page shows iPhone & Add to Cart': (r) =>
        r.body.includes(SEARCH_QUERY) && r.body.includes('id="button-cart"'),
    });
  });

  sleep(0.3);

  group('04_Login', () => {
    const loginPageRes = http.get(`${BASE_URL}/index.php?route=account/login&language=en-gb`);
    step04LoginGet.add(loginPageRes.timings.duration);
    const loginToken = extractToken(loginPageRes.body || '', 'login_token');
    check(loginPageRes, {
      'login page 200 & has Returning Customer': (r) =>
        r.status === 200 && r.body.includes('Returning Customer'),
      'login_token extracted': () => loginToken !== null,
    });

    const loginRes = http.post(
      `${BASE_URL}/index.php?route=account/login.login&language=en-gb&login_token=${loginToken}`,
      {
        email: user.email,
        password: user.password,
      },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    step04LoginPost.add(loginRes.timings.duration);

    const loginJson = parseJsonSafe(loginRes);
    const redirectUrl = loginJson && loginJson.redirect ? loginJson.redirect.replace(/&amp;/g, '&') : '';
    customerToken = extractToken(redirectUrl, 'customer_token');

    check(loginRes, {
      'login POST 200': (r) => r.status === 200,
      'login returned account redirect & customer_token': () =>
        loginJson !== null &&
        !loginJson.error &&
        redirectUrl.includes('route=account/account') &&
        customerToken !== null,
    });

    if (redirectUrl) {
      const accountRes = http.get(redirectUrl);
      step04AccountGet.add(accountRes.timings.duration);
      check(accountRes, {
        'account dashboard 200 & authenticated': (r) =>
          r.status === 200 && r.body.includes('My Account') && r.body.includes('Order History'),
      });
    }
  });

  sleep(0.3);

  group('05_Add_To_Cart', () => {
    const res = http.post(
      `${BASE_URL}/index.php?route=checkout/cart.add&language=en-gb`,
      {
        product_id: PRODUCT_ID,
        quantity: '1',
      },
      { headers: { 'X-Requested-With': 'XMLHttpRequest' } }
    );
    step05AddToCart.add(res.timings.duration);
    const cartJson = parseJsonSafe(res);
    const ok = check(res, {
      'add to cart POST 200': (r) => r.status === 200,
      'add to cart JSON success mentions product': () =>
        cartJson !== null &&
        !cartJson.error &&
        typeof cartJson.success === 'string' &&
        cartJson.success.includes(SEARCH_QUERY),
    });
    if (!ok) {
      console.error(`ADD_TO_CART_FAILED VU=${__VU} ITER=${__ITER} user=${user.email} status=${res.status} body=${res.body}`);
    }
  });

  sleep(0.3);

  group('06_View_Cart', () => {
    const res = http.get(`${BASE_URL}/index.php?route=checkout/cart&language=en-gb`);
    step06ViewCart.add(res.timings.duration);
    check(res, {
      'view cart status 200': (r) => r.status === 200,
      'view cart contains added item & Checkout link': (r) =>
        r.body.includes('Shopping Cart') &&
        r.body.includes(SEARCH_QUERY) &&
        r.body.includes('route=checkout/checkout'),
    });
  });

  if (INCLUDE_ORDER && customerToken) {
    placeCodOrderOptional();
  }

  // Logout at end of iteration so session & cart reset cleanly
  http.get(`${BASE_URL}/index.php?route=account/logout&language=en-gb`);
  sleep(0.5);
}
