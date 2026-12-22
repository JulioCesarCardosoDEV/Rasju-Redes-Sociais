// Converte a pasta docs/ (Markdown, na raiz do projeto) em HTML
// dentro de frontend/public/docs/, para a tela de Documentação exibir.
// Roda automaticamente antes do "npm run dev" e do "npm run build".

import { mkdirSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { basename, dirname, join, relative } from 'node:path'
import { marked } from 'marked'

const SCRIPT_DIR = import.meta.dirname
const ROOT = join(SCRIPT_DIR, '..', '..')
const DOCS_DIR = join(ROOT, 'docs')
const OUT_DIR = join(SCRIPT_DIR, '..', 'public', 'docs')

/** Lista todos os .md da pasta, incluindo as subpastas. */
function listMarkdownFiles(dir) {
  const files = []
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const fullPath = join(dir, entry.name)
    if (entry.isDirectory()) {
      files.push(...listMarkdownFiles(fullPath))
    } else if (entry.name.endsWith('.md')) {
      files.push(fullPath)
    }
  }
  return files
}

/** README.md vira index.html (a página inicial de cada pasta). */
function outputPathFor(mdFile) {
  const rel = relative(DOCS_DIR, mdFile)
  const name = basename(rel, '.md')
  const htmlName = name === 'README' ? 'index.html' : `${name}.html`
  return join(OUT_DIR, dirname(rel), htmlName)
}

/** Quantas pastas o arquivo está abaixo de docs/ (para o link "Início" funcionar). */
function depthOf(mdFile) {
  const dir = dirname(relative(DOCS_DIR, mdFile))
  return dir === '.' ? 0 : dir.split(/[\\/]/).length
}

/** Troca links ".md" por ".html" para navegar entre as páginas geradas. */
function fixLinks(html) {
  return html.replace(/href="([^"]+)"/g, (_, url) => {
    if (!/\.md(#|$)/.test(url)) return `href="${url}"`
    const fixed = url
      .replace(/README\.md(?=#|$)/, 'index.html')
      .replace(/\.md(?=#|$)/, '.html')
    return `href="${fixed}"`
  })
}

function pageTemplate(title, body, homeLink) {
  return `<!doctype html>
<html lang="pt-BR">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${title}</title>
  <style>
    body { font-family: system-ui, sans-serif; color: #293d4c; line-height: 1.6; margin: 0; }
    main { max-width: 760px; margin: 0 auto; padding: 32px 24px 64px; }
    nav { margin-bottom: 24px; font-size: 14px; }
    a { color: #27689b; }
    pre { background: #f7f9fb; padding: 12px; border-radius: 6px; overflow-x: auto; }
    code { font-size: 0.9em; }
    table { border-collapse: collapse; width: 100%; margin: 16px 0; font-size: 14px; }
    th, td { border: 1px solid #e6ecf1; padding: 8px; text-align: left; vertical-align: top; }
    th { background: #f7f9fb; }
  </style>
</head>
<body>
  <main>
    <nav><a href="${homeLink}">← Início da documentação</a></nav>
    ${body}
  </main>
</body>
</html>
`
}

// 1. Apaga a versão antiga para não sobrar página de arquivo que já não existe.
rmSync(OUT_DIR, { recursive: true, force: true })

// 2. Converte cada arquivo.
for (const mdFile of listMarkdownFiles(DOCS_DIR)) {
  const markdown = readFileSync(mdFile, 'utf8')
  const title = markdown.match(/^# (.+)$/m)?.[1] ?? basename(mdFile, '.md')
  const body = fixLinks(marked.parse(markdown))
  const homeLink = '../'.repeat(depthOf(mdFile)) + 'index.html'
  const outFile = outputPathFor(mdFile)

  mkdirSync(dirname(outFile), { recursive: true })
  writeFileSync(outFile, pageTemplate(title, body, homeLink), 'utf8')
  console.log(`docs: ${relative(ROOT, mdFile)} -> ${relative(join(ROOT, 'frontend'), outFile)}`)
}
