"""API web del agente: el frontend le hace POST /chat con {"pregunta": "..."}."""
import logging

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from agente import responder

logging.basicConfig(level=logging.INFO)
log = logging.getLogger("agente")

app = FastAPI(title="Agente IA de la Tienda")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["GET", "POST", "OPTIONS"],
    allow_headers=["*"],
)


class Pregunta(BaseModel):
    pregunta: str = Field(min_length=1, max_length=500)


@app.get("/")
def inicio():
    return {"servicio": "Agente IA de la Tienda", "estado": "funcionando", "chat": "POST /chat"}


@app.post("/chat")
def chat(datos: Pregunta):
    try:
        return {"respuesta": responder(datos.pregunta.strip())}
    except Exception as error:  # el frontend muestra este mensaje
        log.exception("El agente falló")
        raise HTTPException(status_code=502, detail=f"El agente no pudo responder: {error}") from error
