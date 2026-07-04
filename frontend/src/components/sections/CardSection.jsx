import Card from '../ui/Card.jsx'
import SectionTitle from '../ui/SectionTitle.jsx'
import useInView from '../../hooks/useInView.js'

function CardSection({id, eyebrow, title, description, cards, className = ''}) {
  const {ref, isVisible} = useInView()

  return (
    <section
      className={`card-section manuscript-panel ${className}${isVisible ? ' is-visible' : ''}`}
      id={id}
      ref={ref}
      aria-labelledby={`${id}-title`}
    >
      <div className="container">
        <SectionTitle eyebrow={eyebrow} title={title} titleId={`${id}-title`}>
          {description}
        </SectionTitle>
        <div className="card-grid card-grid--three">
          {cards.map((card, index) => (
            <Card key={card.title} style={{'--card-delay': `${index * 110}ms`}} {...card} />
          ))}
        </div>
      </div>
    </section>
  )
}

export default CardSection
