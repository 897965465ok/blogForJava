import {createI18n} from 'vue-i18n'
import en from './English'
import zh from './Chinese'

const messages = {
    en,
    zh,
}

const savedLocale = localStorage.getItem('lang')
const browserLocale = (navigator.language || 'zh').toLowerCase().startsWith('en') ? 'en' : 'zh'

const i18n = createI18n({
    locale: savedLocale || browserLocale,
    fallbackLocale: 'zh',
    messages,
    legacy: false,
    globalInjection: true,
})

export default i18n
