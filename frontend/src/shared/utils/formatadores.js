export function formatarMoeda(valor) {
  const numero = Number(valor || 0)
  return numero.toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL',
  })
}

export function formatarPercentual(valor) {
  const numero = Number(valor || 0)
  return `${numero.toFixed(1).replace('.', ',')}%`
}

export function parseValorDigitado(texto) {
  const limpo = String(texto || '')
    .replace(/[^\d,]/g, '')
    .replace(/\./g, '')
    .replace(',', '.')
  const numero = parseFloat(limpo)
  return Number.isNaN(numero) ? 0 : numero
}