import { Alert, type AlertColor } from '@mui/material'

interface AlertMessageProps {
  severity?: AlertColor
  message: string | null
  onClose?: () => void
}

export function AlertMessage({
  severity = 'error',
  message,
  onClose,
}: AlertMessageProps) {
  if (!message) {
    return null
  }

  return (
    <Alert severity={severity} onClose={onClose} sx={{ mb: 2 }}>
      {message}
    </Alert>
  )
}
