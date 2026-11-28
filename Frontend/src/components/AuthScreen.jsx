import { useState, useEffect, useRef } from 'react'

function AuthScreen({ mode, onModeChange, onClose, onSignIn, onRegister, onSendOtp, onVerifyOtp, onResendOtp }) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [phone, setPhone] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [infoMessage, setInfoMessage] = useState('')

  // OTP Step States
  const [otpStep, setOtpStep] = useState(false)
  const [otpDigits, setOtpDigits] = useState(['', '', '', '', '', ''])
  const [timeLeft, setTimeLeft] = useState(300) // 5 minutes
  const [resendCooldown, setResendCooldown] = useState(30) // 30s cooldown
  const [debugOtpHint, setDebugOtpHint] = useState('')

  const digitRefs = useRef([])
  const isRegister = mode === 'register'

  // Reset states when switching between Sign in and Register
  useEffect(() => {
    setError('')
    setInfoMessage('')
    setOtpStep(false)
    setOtpDigits(['', '', '', '', '', ''])
    setDebugOtpHint('')
  }, [mode])

  // Timer countdown for OTP expiry and resend cooldown
  useEffect(() => {
    if (!otpStep) return
    const interval = setInterval(() => {
      setTimeLeft((prev) => (prev > 0 ? prev - 1 : 0))
      setResendCooldown((prev) => (prev > 0 ? prev - 1 : 0))
    }, 1000)
    return () => clearInterval(interval)
  }, [otpStep])

  function formatTime(seconds) {
    const m = Math.floor(seconds / 60)
    const s = seconds % 60
    return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
  }

  // Handle Send OTP (Step 1 of Registration)
  async function handleSendOtp(event) {
    event.preventDefault()
    setError('')
    setInfoMessage('')

    if (!name.trim() || !email.trim() || password.length < 4) {
      setError('Please provide your name, valid email, and a password of at least 4 characters.')
      return
    }

    setLoading(true)
    try {
      const result = onSendOtp
        ? await onSendOtp(name, email, password, phone)
        : await onRegister(name, email, password)

      if (result?.error) {
        setError(result.error)
      } else {
        setOtpStep(true)
        setTimeLeft(result?.data?.expiresInSeconds || 300)
        setResendCooldown(30)
        setInfoMessage(`We've sent a 6-digit verification code to ${email.trim()}.`)
        if (result?.data?.debugOtp) {
          setDebugOtpHint(result.data.debugOtp)
        }
      }
    } catch (err) {
      setError('Unable to send verification code. Please check your network.')
    } finally {
      setLoading(false)
    }
  }

  // Handle Verify OTP (Step 2 of Registration)
  async function handleVerifyOtp(event) {
    if (event) event.preventDefault()
    setError('')
    const enteredOtp = otpDigits.join('')

    if (enteredOtp.length !== 6) {
      setError('Please enter all 6 digits of the verification code.')
      return
    }

    if (timeLeft <= 0) {
      setError('Verification code has expired. Please request a new code.')
      return
    }

    setLoading(true)
    try {
      const result = onVerifyOtp
        ? await onVerifyOtp(email.trim(), enteredOtp)
        : await onRegister(name, email, password)

      if (result && result.error) {
        setError(result.error)
      }
    } catch (err) {
      setError('Verification failed. Please check the code and try again.')
    } finally {
      setLoading(false)
    }
  }

  // Handle Resend OTP
  async function handleResend() {
    if (resendCooldown > 0 || loading) return
    setError('')
    setLoading(true)

    try {
      const result = onResendOtp
        ? await onResendOtp(email.trim())
        : await onSendOtp(name, email, password, phone)

      if (result?.error) {
        setError(result.error)
      } else {
        setTimeLeft(300)
        setResendCooldown(45)
        setInfoMessage('A fresh verification code has been dispatched to your email.')
        if (result?.data?.debugOtp) {
          setDebugOtpHint(result.data.debugOtp)
        }
      }
    } catch (err) {
      setError('Could not resend code. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  // Handle Sign In submission
  async function handleSignIn(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const result = await onSignIn(email, password)
      if (result && result.error) setError(result.error)
    } finally {
      setLoading(false)
    }
  }

  // Multi-box digit input handlers
  function handleDigitChange(index, value) {
    const digit = value.replace(/\D/g, '').slice(-1)
    const newDigits = [...otpDigits]
    newDigits[index] = digit
    setOtpDigits(newDigits)

    // Auto-advance to next box
    if (digit && index < 5) {
      digitRefs.current[index + 1]?.focus()
    }
  }

  function handleDigitKeyDown(index, e) {
    if (e.key === 'Backspace' && !otpDigits[index] && index > 0) {
      digitRefs.current[index - 1]?.focus()
    }
  }

  function handleDigitPaste(e) {
    e.preventDefault()
    const pasted = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, 6)
    if (pasted.length > 0) {
      const newDigits = [...otpDigits]
      for (let i = 0; i < 6; i++) {
        newDigits[i] = pasted[i] || ''
      }
      setOtpDigits(newDigits)
      const nextIndex = Math.min(pasted.length, 5)
      digitRefs.current[nextIndex]?.focus()
    }
  }

  return (
    <div className="flex min-h-svh items-center justify-center bg-canvas p-6 font-sans text-ink">
      <section className="w-full max-w-md rounded-window bg-white p-8 shadow-window">
        <div className="flex items-center justify-between">
          <p className="text-sm font-semibold tracking-wider text-muted uppercase">Archivalia E-Library</p>
          <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-medium text-emerald-700">
            <span className="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
            SOA Microservices
          </span>
        </div>

        {/* Header content based on mode & step */}
        {isRegister && otpStep ? (
          <div className="mt-4">
            <h1 className="text-2xl font-bold tracking-tight text-ink">Verify Your Email</h1>
            <p className="mt-1.5 text-sm text-muted">
              Enter the 6-digit code sent to <strong className="font-medium text-ink">{email}</strong>
            </p>
          </div>
        ) : (
          <div className="mt-4">
            <h1 className="text-2xl font-bold tracking-tight text-ink">{isRegister ? 'Create an account' : 'Sign in'}</h1>
            <p className="mt-1 text-sm text-muted">
              {isRegister
                ? 'Join Archivalia to borrow books, read digital resources, and track research.'
                : 'Sign in to access your library card and circulation history.'}
            </p>
          </div>
        )}

        {/* STEP 2: OTP VERIFICATION VIEW */}
        {isRegister && otpStep ? (
          <form className="mt-6 space-y-5" onSubmit={handleVerifyOtp}>
            <div>
              <label className="block text-xs font-semibold tracking-wider uppercase text-muted mb-2 text-center">
                6-Digit Verification Code
              </label>
              <div className="flex justify-between gap-2" onPaste={handleDigitPaste}>
                {otpDigits.map((digit, i) => (
                  <input
                    key={i}
                    ref={(el) => (digitRefs.current[i] = el)}
                    type="text"
                    inputMode="numeric"
                    maxLength={1}
                    value={digit}
                    onChange={(e) => handleDigitChange(i, e.target.value)}
                    onKeyDown={(e) => handleDigitKeyDown(i, e)}
                    className="h-12 w-12 rounded-xl border border-border bg-field text-center text-xl font-bold text-ink outline-none transition focus:border-navy focus:bg-white focus:ring-2 focus:ring-navy/20"
                    autoFocus={i === 0}
                  />
                ))}
              </div>
            </div>

            {/* Live timer and status */}
            <div className="flex items-center justify-between text-xs text-muted">
              <span className={`font-mono font-medium ${timeLeft < 60 ? 'text-rose-600 font-bold' : ''}`}>
                ⏱ Code expires in {formatTime(timeLeft)}
              </span>
              <button
                type="button"
                onClick={handleResend}
                disabled={resendCooldown > 0 || loading}
                className="font-medium text-navy hover:underline disabled:opacity-40 disabled:hover:no-underline"
              >
                {resendCooldown > 0 ? `Resend in ${resendCooldown}s` : 'Resend code'}
              </button>
            </div>

            {infoMessage ? (
              <div className="rounded-lg bg-sky-50 p-2.5 text-xs text-sky-800 border border-sky-100">
                {infoMessage}
              </div>
            ) : null}

            {debugOtpHint ? (
              <div className="rounded-lg bg-amber-50 p-2 text-xs text-amber-800 border border-amber-200 text-center">
                💡 <span className="font-semibold">Demo Hint:</span> Your verification code is <code className="font-bold underline">{debugOtpHint}</code>
              </div>
            ) : null}

            {error ? <p className="text-sm font-medium text-rose-600">{error}</p> : null}

            <button
              type="submit"
              disabled={loading || otpDigits.join('').length !== 6}
              className="h-11 w-full rounded-xl bg-navy text-sm font-semibold text-white shadow-sm transition hover:bg-navy/90 disabled:opacity-50"
            >
              {loading ? 'Verifying...' : 'Verify & Enter Library'}
            </button>

            <button
              type="button"
              onClick={() => {
                setOtpStep(false)
                setError('')
              }}
              className="w-full text-center text-xs text-muted hover:text-ink"
            >
              ← Edit details or try another email
            </button>
          </form>
        ) : (
          /* STEP 1: REGISTRATION / LOGIN FORM */
          <form className="mt-6 space-y-4" onSubmit={isRegister ? handleSendOtp : handleSignIn}>
            {isRegister ? (
              <>
                <Field label="Full Name" value={name} onChange={setName} autoComplete="name" placeholder="e.g. Jane Austen" required />
                <Field
                  label="Academic / Personal Email"
                  type="email"
                  value={email}
                  onChange={setEmail}
                  autoComplete="email"
                  placeholder="e.g. jane@university.edu"
                  required
                />
                <Field
                  label="Password"
                  type="password"
                  value={password}
                  onChange={setPassword}
                  autoComplete="new-password"
                  placeholder="At least 4 characters"
                  required
                />
                <Field
                  label="Phone Number (Optional)"
                  type="tel"
                  value={phone}
                  onChange={setPhone}
                  autoComplete="tel"
                  placeholder="e.g. 9876543210"
                />
              </>
            ) : (
              <>
                <Field
                  label="Email"
                  type="email"
                  value={email}
                  onChange={setEmail}
                  autoComplete="email"
                  placeholder="name@archivalia.test"
                  required
                />
                <Field
                  label="Password"
                  type="password"
                  value={password}
                  onChange={setPassword}
                  autoComplete="current-password"
                  placeholder="Enter your password"
                  required
                />
              </>
            )}

            {error ? <p className="text-sm font-medium text-rose-600">{error}</p> : null}

            <button
              type="submit"
              disabled={loading}
              className="h-11 w-full rounded-xl bg-navy text-sm font-semibold text-white shadow-sm transition hover:bg-navy/90 disabled:opacity-50"
            >
              {loading ? 'Processing...' : isRegister ? 'Send Verification Code →' : 'Sign in'}
            </button>
          </form>
        )}

        {!isRegister && (
          <div className="mt-5 rounded-xl border border-dashed border-border bg-canvas/60 p-3 text-xs leading-5 text-muted">
            <span className="font-semibold text-ink">Demo Accounts:</span>
            <br />
            Student: <code className="font-medium text-ink">user@archivalia.test</code> / <code className="text-ink">user123</code>
            <br />
            Admin: <code className="font-medium text-ink">admin@archivalia.test</code> / <code className="text-ink">admin123</code>
          </div>
        )}

        <p className="mt-5 text-center text-sm text-muted">
          {isRegister ? 'Already have an account?' : 'New to Archivalia?'}{' '}
          <button
            type="button"
            onClick={() => onModeChange(isRegister ? 'login' : 'register')}
            className="font-semibold text-navy hover:underline"
          >
            {isRegister ? 'Sign in' : 'Register with Email'}
          </button>
        </p>

        <div className="mt-3 text-center">
          <button type="button" onClick={onClose} className="text-xs text-muted hover:text-ink">
            ← Back to library catalog
          </button>
        </div>
      </section>
    </div>
  )
}

function Field({ label, type = 'text', value, onChange, autoComplete, placeholder, required }) {
  return (
    <label className="block text-xs font-semibold tracking-wider text-muted uppercase">
      {label}
      <input
        type={type}
        value={value}
        required={required}
        placeholder={placeholder}
        autoComplete={autoComplete}
        onChange={(event) => onChange(event.target.value)}
        className="mt-1 h-11 w-full rounded-xl border border-border bg-field px-3.5 text-sm font-normal text-ink outline-none transition focus:border-navy focus:bg-white focus:ring-2 focus:ring-navy/20"
      />
    </label>
  )
}

export default AuthScreen
