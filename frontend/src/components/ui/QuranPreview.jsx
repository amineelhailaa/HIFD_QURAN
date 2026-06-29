import useInView from '../../hooks/useInView.js'

const ayahs = [
  'بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ',
  'الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ',
  'الرَّحْمَٰنِ الرَّحِيمِ',
  'مَالِكِ يَوْمِ الدِّينِ',
  'إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ',
  'اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ',
  'صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ',
]

function QuranPreview() {
  const {ref, isVisible} = useInView()

  return (
    <article
      className={`quran-preview${isVisible ? ' is-visible' : ''}`}
      ref={ref}
      aria-label="Surah Al-Fatiha preview"
    >
      <header className="quran-preview__header">
        <h3>Surah Al-Fatiha</h3>
        <span dir="rtl">الفاتحة</span>
      </header>
      <ol className="quran-preview__list">
        {ayahs.map((ayah, index) => (
          <li key={ayah} style={{'--ayah-delay': `${index * 70}ms`}}>
            <span className="quran-preview__number">
              <span>{index + 1}</span>
            </span>
            <p dir="rtl">{ayah}</p>
          </li>
        ))}
      </ol>
    </article>
  )
}

export default QuranPreview
