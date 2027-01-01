"""Searches the same Pinecone index as the Java app, using LangChain.

Setup, from this folder:
    python3 -m venv .venv
    .venv/bin/pip install -r requirements.txt

Use:
    .venv/bin/python project_search.py "something to stop my plants dying"

It needs PINECONE_API_KEY in the project's .env file. It does not ask Gemini, so it costs nothing.
"""

import os
import sys
from pathlib import Path

from dotenv import load_dotenv
from langchain_huggingface import HuggingFaceEmbeddings
from langchain_pinecone import PineconeVectorStore

# These must match the Java app, or the search finds nothing or compares the wrong numbers.
INDEX = "electra-projects"
NAMESPACE = "default"  # where LangChain4j stores entries
TEXT_FIELD = "text_segment"  # the field where LangChain4j puts the text
EMBEDDING_MODEL = "sentence-transformers/all-MiniLM-L6-v2"
MAX_PROJECTS = 5
MIN_SCORE = 0.62


def open_store() -> PineconeVectorStore:
    load_dotenv(Path(__file__).parent.parent / ".env")
    if not os.environ.get("PINECONE_API_KEY"):
        sys.exit("PINECONE_API_KEY is missing from .env")
    return PineconeVectorStore(
        index_name=INDEX,
        namespace=NAMESPACE,
        text_key=TEXT_FIELD,
        embedding=HuggingFaceEmbeddings(model_name=EMBEDDING_MODEL),
    )


def find_projects(store: PineconeVectorStore, wish: str) -> list[tuple[str, float]]:
    """The titles and scores of the closest projects, best first."""
    matches = store.similarity_search_with_relevance_scores(wish, k=MAX_PROJECTS)
    # The stored text is "Title. Description".
    return [(text.page_content.split(". ")[0], score) for text, score in matches if score >= MIN_SCORE]


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit('Use: project_search.py "what you want to build"')
    found = find_projects(open_store(), sys.argv[1])
    if not found:
        print("Nothing close enough.")
    for title, score in found:
        print(f"{score:.3f}  {title}")
