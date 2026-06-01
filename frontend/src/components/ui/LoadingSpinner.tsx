import { Box, CircularProgress } from '@mui/material'

interface LoadingSpinnerProps {
  fullPage?: boolean
}

export function LoadingSpinner({ fullPage = false }: LoadingSpinnerProps) {
  return (
    <Box
      display="flex"
      justifyContent="center"
      alignItems="center"
      minHeight={fullPage ? '60vh' : 120}
    >
      <CircularProgress color="primary" />
    </Box>
  )
}
