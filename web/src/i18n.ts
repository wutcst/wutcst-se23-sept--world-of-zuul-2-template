import en from './locales/en-US.json'
import zh from './locales/zh-CN.json'
import type { Locale } from './types'

const messages: Record<Locale, Record<string, string>> = {
  'zh-CN': zh,
  'en-US': en,
}

export function translate(locale: Locale, key: string): string {
  return messages[locale][key] ?? messages['en-US'][key] ?? key
}
