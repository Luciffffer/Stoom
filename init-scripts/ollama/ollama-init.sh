#!/usr/bin/env bash
set -e

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🕰️ Waiting for Ollama API to be ready..."
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

MAX_WAIT_SECONDS=300
WAITED=0

while ! ollama list >/dev/null 2>&1; do
  if [ "$WAITED" -ge "$MAX_WAIT_SECONDS" ]; then
    echo "❌ ERROR: Ollama API did not become ready within ${MAX_WAIT_SECONDS}s"
    exit 1
  fi
  sleep 3
  WAITED=$((WAITED + 3))
done

echo "✅ Ollama API is ready"
echo ""

# ---------------------------------------------------------------
# Build model list from environment variables
# ---------------------------------------------------------------
MODELS=""

[ -n "$CHAT_MODEL" ] && MODELS="$MODELS $CHAT_MODEL"
[ -n "$EMBEDDING_MODEL" ] && MODELS="$MODELS $EMBEDDING_MODEL"

MODELS=$(echo "$MODELS" | xargs || true)

if [ -z "$MODELS" ]; then
  echo "⚠️ No models specified in CHAT_MODEL or EMBEDDING_MODEL"
else
  echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  echo "📦 Pulling models: $MODELS"
  echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
  echo ""

  for model in $MODELS; do
    if ollama list | grep -q "^$model"; then
      echo "✅ $model already present"
    else
      echo "📥 Pulling model: $model"
      ollama pull "$model"
      echo "✅ Successfully pulled: $model"
    fi
    echo ""
  done
fi

if [ -n "$OLLAMA_API_KEY" ]; then
  ollama login --api-key "$OLLAMA_API_KEY"
fi

echo "✨ All models ready"
