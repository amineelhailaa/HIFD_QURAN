function Card({title, text, icon, style}) {
  return (
    <article className="info-card" style={style}>
      <img className="info-card__icon" src={icon} alt="" aria-hidden="true" />
      <h3>{title}</h3>
      <p>{text}</p>
    </article>
  )
}

export default Card
