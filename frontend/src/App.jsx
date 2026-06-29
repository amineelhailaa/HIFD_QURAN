import Home from './pages/Home.jsx'
import MemorizationPlanPage from './pages/MemorizationPlanPage.jsx'
import RamadanCursor from './components/ui/RamadanCursor.jsx'
import ScrollAtmosphere from './components/ui/ScrollAtmosphere.jsx'

function App() {
  const isPlanPage = window.location.pathname === '/memorization-plan'

  return (
    <>
      <ScrollAtmosphere />
      {isPlanPage ? <MemorizationPlanPage /> : <Home />}
      <RamadanCursor />
    </>
  )
}

export default App
