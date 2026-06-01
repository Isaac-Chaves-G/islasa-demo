import {
  Card,
  CardContent,
  Typography,
  List,
  ListItem,
  ListItemText,
  Chip,
  Box,
} from '@mui/material'
import type { ActivityMessage } from '@/types'

interface ActivityFeedProps {
  messages: ActivityMessage[]
  connected: boolean
}

export function ActivityFeed({ messages, connected }: ActivityFeedProps) {
  return (
    <Card>
      <CardContent>
        <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
          <Typography variant="h6">Actividad en tiempo real</Typography>
          <Chip
            label={connected ? 'Conectado' : 'Desconectado'}
            color={connected ? 'success' : 'default'}
            size="small"
          />
        </Box>
        {messages.length === 0 ? (
          <Typography color="text.secondary" variant="body2">
            Sin notificaciones recientes. Las acciones del sistema aparecerán aquí.
          </Typography>
        ) : (
          <List dense>
            {messages.map((msg, index) => (
              <ListItem key={`${msg.timestamp}-${index}`} divider>
                <ListItemText
                  primary={msg.message}
                  secondary={new Date(msg.timestamp).toLocaleString('es-CO')}
                />
              </ListItem>
            ))}
          </List>
        )}
      </CardContent>
    </Card>
  )
}
