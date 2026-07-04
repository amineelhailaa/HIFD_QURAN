function Button({as: Component = 'button', children, variant = 'primary', size = 'normal', className = '', ...props}) {
  const classes = ['button', `button--${variant}`, `button--${size}`, className]
    .filter(Boolean)
    .join(' ')

  return (
    <Component className={classes} type={Component === 'button' ? 'button' : undefined} {...props}>
      {children}
    </Component>
  )
}

export default Button
