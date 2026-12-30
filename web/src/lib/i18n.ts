import type { AppLanguage } from './types';

export const i18n = {
  greeting: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Horas & Dame,'
      : lang === 'en'
        ? 'Grace and Peace,'
        : lang === 'la'
          ? 'Pax Domini,'
          : 'Berkah Dalem,',

  navHome: (lang: AppLanguage) =>
    lang === 'bt' ? 'Jabu' : lang === 'en' ? 'Home' : lang === 'la' ? 'Domus' : 'Beranda',

  navBible: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Bibel'
      : lang === 'en'
        ? 'Holy Scripture'
        : lang === 'la'
          ? 'Sacra Scriptura'
          : 'Kitab Suci',

  navCalendar: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Liturgical Calendar'
      : lang === 'la'
        ? 'Calendarium Liturgicum'
        : 'Kalender Liturgi',

  navWorship: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Parpunguan'
      : lang === 'en'
        ? 'Worship'
        : lang === 'la'
          ? 'Cultus'
          : 'Ibadah',

  headingWordOfGod: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Hata ni Debata'
      : lang === 'en'
        ? 'Word of God'
        : lang === 'la'
          ? 'Verbum Dei'
          : 'Firman Allah',

  headingMagisterium: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Magisterium dohot Poda ni Huria Katolik'
      : lang === 'en'
        ? 'Magisterium and Catholic Teaching'
        : lang === 'la'
          ? 'Magisterium et Doctrina Ecclesiae'
          : 'Magisterium dan Ajaran Gereja Katolik',

  headingHymnal: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Buku Ende'
      : lang === 'en'
        ? 'Hymnal'
        : lang === 'la'
          ? 'Liber Cantuum'
          : 'Buku Lagu',

  headingAnnouncements: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Barita'
      : lang === 'en'
        ? 'Announcements'
        : lang === 'la'
          ? 'Nuntii'
          : 'Pengumuman',

  headingApp: (lang: AppLanguage) =>
    lang === 'en' ? 'Application' : lang === 'la' ? 'Applicatio' : 'Aplikasi',

  subOldTestament: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Padan na Robi'
      : lang === 'en'
        ? 'Old Testament'
        : lang === 'la'
          ? 'Vetus Testamentum'
          : 'Perjanjian Lama',

  subDeutero: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Deuterocanonical'
      : lang === 'la'
        ? 'Deuterocanonici'
        : 'Deutrokanonika',

  subNewTestament: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Padan na Imbaru'
      : lang === 'en'
        ? 'New Testament'
        : lang === 'la'
          ? 'Novum Testamentum'
          : 'Perjanjian Baru',

  chapterLabel: (lang: AppLanguage, chapter: number) =>
    lang === 'bt'
      ? `Bindu ${chapter}`
      : lang === 'en'
        ? `Chapter ${chapter}`
        : lang === 'la'
          ? `Capitulum ${chapter}`
          : `Pasal ${chapter}`,

  chapterUnit: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'bindu'
      : lang === 'en'
        ? 'chapters'
        : lang === 'la'
          ? 'capitula'
          : 'pasal',

  verseUnit: (lang: AppLanguage) =>
    lang === 'en' ? 'verses' : lang === 'la' ? 'versus' : 'ayat',

  bookListTitle: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Daftar Bibel'
      : lang === 'en'
        ? 'List of Books'
        : lang === 'la'
          ? 'Index Librorum'
          : 'Daftar Kitab Suci',

  readingsToday: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Sijahaon Sadarion'
      : lang === 'en'
        ? "Today's Readings"
        : lang === 'la'
          ? 'Lectiones Hodiernae'
          : 'Bacaan Hari Ini',

  verseToday: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Ayat Sadarion'
      : lang === 'en'
        ? 'Verse of the Day'
        : lang === 'la'
          ? 'Versus Diei'
          : 'Ayat Hari Ini',

  listenReadings: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Tangihon sijahaon'
      : lang === 'en'
        ? 'Listen to readings'
        : lang === 'la'
          ? 'Audi lectiones'
          : 'Dengarkan bacaan',

  liturgicalColorsTitle: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Liturgical Colors'
      : lang === 'la'
        ? 'Colores Liturgici'
        : 'Warna Liturgi',

  prayersTitle: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Punguan Tangiang'
      : lang === 'en'
        ? 'Prayers'
        : lang === 'la'
          ? 'Orationes'
          : 'Kumpulan Doa',

  rosaryTitle: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Tangiang Rosario'
      : lang === 'en'
        ? 'Rosary'
        : lang === 'la'
          ? 'Rosarium'
          : 'Doa Rosario',

  novenaTitle: (lang: AppLanguage) =>
    lang === 'bt' ? 'Tangiang Novena' : 'Novena',

  eucharistTitle: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Order of Mass'
      : lang === 'la'
        ? 'Ordo Missae'
        : 'Tata Perayaan Ekaristi',

  liturgyWordTitle: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Liturgy of the Word'
      : lang === 'la'
        ? 'Liturgia Verbi'
        : 'Tata Perayaan Liturgi Sabda',

  massTextsTitle: (lang: AppLanguage) =>
    lang === 'en'
      ? 'Mass Texts'
      : lang === 'la'
        ? 'Textus Missae'
        : 'Teks Misa',

  settingsTitle: (lang: AppLanguage) =>
    lang === 'en' ? 'Settings' : lang === 'la' ? 'Optiones' : 'Pengaturan',

  profileTitle: (lang: AppLanguage) =>
    lang === 'en' ? 'Profile' : lang === 'la' ? 'Profilum' : 'Profil',

  developerTitle: (lang: AppLanguage) =>
    lang === 'en'
      ? 'App Developer'
      : lang === 'la'
        ? 'Auctor Applicationis'
        : 'Pengembang Aplikasi',

  offeringTitle: (lang: AppLanguage) =>
    lang === 'bt'
      ? 'Pelean Holong'
      : lang === 'en'
        ? 'Love Offering'
        : lang === 'la'
          ? 'Oblatio Caritatis'
          : 'Persembahan Kasih',

  magisteriumCategoryTitle: (category: string | undefined, lang: AppLanguage) => {
    switch ((category || '').toUpperCase()) {
      case 'DOCTRINE':
        return lang === 'la' ? 'Doctrina' : 'Doctrine';
      case 'DOGMA':
        return 'Dogma';
      case 'KATEKISMUS':
      case 'CCC':
      case 'KOMPENDIUM':
        return lang === 'la'
          ? 'Catechismus (CCC)'
          : lang === 'en'
            ? 'Catechism (CCC)'
            : 'Katekismus (CCC)';
      case 'COCL_KHK':
      case 'HUKUM_KANONIK':
        return lang === 'la'
          ? 'Codex Iuris Canonici'
          : lang === 'en'
            ? 'Canon Law (CIC)'
            : 'Hukum Kanonik';
      case 'LITURGI':
        return lang === 'la'
          ? 'Liturgia'
          : lang === 'en'
            ? 'Liturgy'
            : 'Liturgi';
      case 'DOKUMEN_LITURGI':
      case 'LITURGY_NORM':
        return lang === 'la'
          ? 'Documenta Liturgica'
          : lang === 'en'
            ? 'Liturgical Documents'
            : 'Dokumen Liturgi';
      default:
        return lang === 'la'
          ? 'Catechismus (CCC)'
          : lang === 'en'
            ? 'Catechism (CCC)'
            : 'Katekismus (CCC)';
    }
  },

  magisteriumCategoryTitleId: (category: string | undefined) => {
    switch ((category || '').toUpperCase()) {
      case 'DOCTRINE':
        return 'Doctrine';
      case 'DOGMA':
        return 'Dogma';
      case 'KATEKISMUS':
      case 'CCC':
      case 'KOMPENDIUM':
        return 'Katekismus (CCC)';
      case 'COCL_KHK':
      case 'HUKUM_KANONIK':
        return 'Hukum Kanonik';
      case 'LITURGI':
        return 'Liturgi';
      case 'DOKUMEN_LITURGI':
      case 'LITURGY_NORM':
        return 'Dokumen Liturgi';
      default:
        return 'Katekismus (CCC)';
    }
  },
};
