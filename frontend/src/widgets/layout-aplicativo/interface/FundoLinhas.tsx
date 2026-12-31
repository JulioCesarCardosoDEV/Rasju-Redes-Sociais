import { useEffect, useRef } from 'react'

import { animarFios } from './animarFios'
import styles from './FundoLinhas.module.css'

export function FundoLinhas() {
  const tela = useRef<HTMLCanvasElement>(null)

  useEffect(() => {
    if (!tela.current) return
    return animarFios(tela.current)
  }, [])

  return <canvas ref={tela} className={styles.root} aria-hidden="true" />
}
