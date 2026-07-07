import {Link} from 'react-router-dom'
import quranSketch from '../../assets/images/dashboard-quran-sketch.png'
import AssetIcon from '../ui/DashboardAssetIcon.jsx'
import Button from '../ui/Button.jsx'

export function NoPlanPanel() {
  return (
    <section className="dashboard-panel dashboard-empty-plan">
      <img src={quranSketch} alt="" aria-hidden="true" />
      <div>
        <span className="dashboard-panel__label">Set up your learning</span>
        <h2>No learning plan yet</h2>
        <p>Choose your reciter, path, and daily rhythm to begin memorizing with a clear routine.</p>
        <Button as={Link} to="/start-memorizing">Start memorizing</Button>
      </div>
    </section>
  )
}

export function PanelHeading({icon, title, titleId, action}) {
  return (
    <div className="dashboard-panel__heading">
      <div>
        {icon && <AssetIcon src={icon} />}
        <h2 id={titleId}>{title}</h2>
      </div>
      {action && <span>{action}</span>}
    </div>
  )
}

export function EmptyPanelText({title, text}) {
  return (
    <div className="dashboard-panel__empty">
      <h3>{title}</h3>
      <p>{text}</p>
    </div>
  )
}

export function CircularProgress({value}) {
  return (
    <div className="dashboard-progress-ring" style={{'--dashboard-progress': value}}>
      <svg viewBox="0 0 120 120" aria-hidden="true">
        <circle className="dashboard-progress-ring__track" cx="60" cy="60" r="49" />
        <circle className="dashboard-progress-ring__value" cx="60" cy="60" r="49" pathLength="100" />
      </svg>
      <div>
        <strong>{value}%</strong>
        <span>Memorized</span>
      </div>
    </div>
  )
}
