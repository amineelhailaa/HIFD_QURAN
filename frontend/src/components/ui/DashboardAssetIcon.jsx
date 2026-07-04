function DashboardAssetIcon({src, size = 21, className = ''}) {
  const classNames = ['dashboard-asset-icon', className].filter(Boolean).join(' ')

  return (
    <img
      className={classNames}
      src={src}
      alt=""
      width={size}
      height={size}
      style={{'--dashboard-icon-size': `${size}px`}}
      aria-hidden="true"
    />
  )
}

export default DashboardAssetIcon
