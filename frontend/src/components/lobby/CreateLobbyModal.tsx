import React, {useState} from 'react';
import {Button, Dialog, DialogActions, DialogContent, DialogTitle, Stack, TextField,} from '@mui/material';
import type {CreateLobbyRequest} from '../../types/lobby';

interface CreateLobbyModalProps {
  gameId: string;
  gameName: string;
  onSubmit: (request: CreateLobbyRequest) => void;
  onClose: () => void;
}

export default function CreateLobbyModal({ gameId, gameName, onSubmit, onClose }: CreateLobbyModalProps) {
  const [name, setName] = useState(`${gameName} Match`);
  const [minPlayers, setMinPlayers] = useState(2);
  const [maxPlayers, setMaxPlayers] = useState(4);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit({
      gameId,
      name,
      minPlayers,
      maxPlayers,
    });
  };

  return (
      <Dialog open onClose={onClose} maxWidth="sm" fullWidth>
          <DialogTitle>Create Lobby</DialogTitle>
          <form onSubmit={handleSubmit}>
              <DialogContent>
                  <Stack spacing={3}>
                      <TextField
                          label="Lobby Name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
                          fullWidth
                          autoFocus
            />

                      <TextField
                          label="Min Players"
              type="number"
                          inputProps={{min: 1, max: maxPlayers}}
              value={minPlayers}
              onChange={(e) => setMinPlayers(parseInt(e.target.value))}
              required
                          fullWidth
            />

                      <TextField
                          label="Max Players"
              type="number"
                          inputProps={{min: minPlayers, max: 10}}
              value={maxPlayers}
              onChange={(e) => setMaxPlayers(parseInt(e.target.value))}
              required
                          fullWidth
            />
                  </Stack>
              </DialogContent>
              <DialogActions>
                  <Button onClick={onClose}>Cancel</Button>
                  <Button type="submit" variant="contained">
                      Create Lobby
                  </Button>
              </DialogActions>
          </form>
      </Dialog>
  );
}
