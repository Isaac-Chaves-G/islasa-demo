/**
 * Adaptador de localStorage compatible con Vite + redux-persist.
 * Evita el error "storage.getItem is not a function" del import CJS por defecto.
 */
const storage = {
  getItem(key: string): Promise<string | null> {
    return Promise.resolve(localStorage.getItem(key))
  },
  setItem(key: string, value: string): Promise<void> {
    localStorage.setItem(key, value)
    return Promise.resolve()
  },
  removeItem(key: string): Promise<void> {
    localStorage.removeItem(key)
    return Promise.resolve()
  },
}

export default storage
