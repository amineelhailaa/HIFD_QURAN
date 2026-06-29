import useInView from '../../hooks/useInView.js'

const reciterRows = [
  [
    'Mishary Rashid Alafasy',
    'Maher Al-Muaiqly',
    'Saud Al-Shuraim',
    'Mahmoud Khalil Al-Husary',
    'Yasser Al-Dosari',
  ],
  [
    'Abdul Basit Abdus Samad',
    'Abdul Rahman Al-Sudais',
    'Muhammad Siddiq Al-Minshawi',
    'Saad Al-Ghamdi',
    'Abdullah Basfar',
  ],
]

function ReciterList({reciters, hidden = false}) {
  return (
    <ul className="reciters-marquee__list" aria-hidden={hidden}>
      {reciters.map((reciter) => (
        <li className="reciter-card" key={reciter}>{reciter}</li>
      ))}
    </ul>
  )
}

function ReciterRow({reciters, direction}) {
  return (
    <div className={`reciters-marquee reciters-marquee--${direction}`} aria-label="Supported reciters">
      <div className="reciters-marquee__track">
        <ReciterList reciters={reciters} />
        <ReciterList reciters={reciters} hidden />
      </div>
    </div>
  )
}

function RecitersSection() {
  const {ref, isVisible} = useInView()

  return (
    <section
      className={`reciters-section manuscript-panel${isVisible ? ' is-visible' : ''}`}
      ref={ref}
      aria-labelledby="reciters-title"
    >
      <div className="container">
        <div className="section-title">
          <div className="section-title__eyebrow">
            <span>Supported Reciters</span>
          </div>
          <h2 id="reciters-title">Listen with trusted voices</h2>
        </div>
      </div>
      <div className="reciters-section__rows">
        <ReciterRow reciters={reciterRows[0]} direction="left" />
        <ReciterRow reciters={reciterRows[1]} direction="right" />
      </div>
    </section>
  )
}

export default RecitersSection
