import { useEffect, useState, type ReactNode } from 'react'
import { Grid, Card, CardContent, Typography, Box } from '@mui/material'
import PeopleIcon from '@mui/icons-material/People'
import SecurityIcon from '@mui/icons-material/Security'
import LockIcon from '@mui/icons-material/Lock'
import { PageHeader } from '@/components/ui/PageHeader'
import { ActivityFeed } from '@/components/activity/ActivityFeed'
import { LoadingSpinner } from '@/components/ui/LoadingSpinner'
import { useAppSelector } from '@/hooks/useAppDispatch'
import { useWebSocket } from '@/hooks/useWebSocket'
import { usuarioService } from '@/api/usuarioService'
import { roleService } from '@/api/roleService'
import { permisoService } from '@/api/permisoService'
import { hasRole } from '@/utils/auth'

interface StatCardProps {
  title: string
  value: number | string
  icon: ReactNode
  color: string
}

function StatCard({ title, value, icon, color }: StatCardProps) {
  return (
    <Card>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="center">
          <Box>
            <Typography color="text.secondary" variant="body2">
              {title}
            </Typography>
            <Typography variant="h4" fontWeight={700}>
              {value}
            </Typography>
          </Box>
          <Box
            sx={{
              bgcolor: color,
              color: '#fff',
              borderRadius: 2,
              p: 1.5,
              display: 'flex',
            }}
          >
            {icon}
          </Box>
        </Box>
      </CardContent>
    </Card>
  )
}

export function DashboardPage() {
  const { role, email } = useAppSelector((state) => state.auth)
  const { messages, connected } = useWebSocket(true)
  const [stats, setStats] = useState({ usuarios: 0, roles: 0, permisos: 0 })
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const loadStats = async () => {
      setLoading(true)
      try {
        const requests: Promise<number>[] = []

        if (hasRole(role, ['ADMIN', 'ENTRENADOR'])) {
          requests.push(
            usuarioService.getAll().then((r) => r.data.length),
          )
        }

        if (hasRole(role, ['ADMIN'])) {
          requests.push(
            roleService.getAll().then((r) => r.data.length),
            permisoService.getAll().then((r) => r.data.length),
          )
        }

        const results = await Promise.all(requests)
        setStats({
          usuarios: results[0] ?? 0,
          roles: hasRole(role, ['ADMIN']) ? (results[1] ?? 0) : 0,
          permisos: hasRole(role, ['ADMIN']) ? (results[2] ?? 0) : 0,
        })
      } catch {
        // stats are optional on dashboard
      } finally {
        setLoading(false)
      }
    }

    void loadStats()
  }, [role])

  if (loading) {
    return <LoadingSpinner fullPage />
  }

  return (
    <>
      <PageHeader
        title="Dashboard"
        subtitle={`Bienvenido, ${email ?? 'usuario'}. Rol: ${role ?? 'N/A'}`}
      />
      <Grid container spacing={3} sx={{ mb: 3 }}>
        {hasRole(role, ['ADMIN', 'ENTRENADOR']) && (
          <Grid item xs={12} sm={4}>
            <StatCard
              title="Usuarios"
              value={stats.usuarios}
              icon={<PeopleIcon />}
              color="#0d47a1"
            />
          </Grid>
        )}
        {hasRole(role, ['ADMIN']) && (
          <>
            <Grid item xs={12} sm={4}>
              <StatCard
                title="Roles"
                value={stats.roles}
                icon={<SecurityIcon />}
                color="#00897b"
              />
            </Grid>
            <Grid item xs={12} sm={4}>
              <StatCard
                title="Permisos"
                value={stats.permisos}
                icon={<LockIcon />}
                color="#5e35b1"
              />
            </Grid>
          </>
        )}
      </Grid>
      <ActivityFeed messages={messages} connected={connected} />
    </>
  )
}
