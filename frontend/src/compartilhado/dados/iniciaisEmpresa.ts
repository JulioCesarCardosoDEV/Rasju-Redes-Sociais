/** Duas primeiras iniciais do nome, para quando não há logo. */
export function iniciaisDaEmpresa(nome: string) {
  return nome
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((palavra) => palavra[0].toUpperCase())
    .join('')
}
