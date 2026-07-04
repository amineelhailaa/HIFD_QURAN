function SectionTitle({eyebrow, title, titleId, children}) {
  return (
    <div className="section-title">
      {eyebrow && (
        <div className="section-title__eyebrow">
          <span>{eyebrow}</span>
        </div>
      )}
      <h2 id={titleId}>{title}</h2>
      {children && <p>{children}</p>}
    </div>
  )
}

export default SectionTitle
