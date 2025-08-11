/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_URL?: string
  // adauga aici si alte env-uri VITE_*
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
