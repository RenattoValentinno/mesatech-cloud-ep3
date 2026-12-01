export const msalConfig = {
  auth: {
    clientId: import.meta.env.VITE_AZURE_CLIENT_ID,
    authority: `https://login.microsoftonline.com/${import.meta.env.VITE_AZURE_TENANT_ID}`,
    redirectUri: import.meta.env.VITE_REDIRECT_URI || "http://localhost:5173",
  },
  cache: {
    cacheLocation: "sessionStorage",
    storeAuthStateInCookie: false,
  },
};

export const loginRequest = {
  scopes: import.meta.env.VITE_API_SCOPE
    ? [import.meta.env.VITE_API_SCOPE]
    : ["openid", "profile", "email"],
};

export const BFF_URL = import.meta.env.VITE_BFF_URL || "http://localhost:8080";