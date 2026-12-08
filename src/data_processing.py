import pandas as pd
import os

df = pd.read_csv("../data/raw/twitter_training.csv", header=None)

df.columns = ["id", "entity", "sentiment", "text"]
print("Dimensiunea initiala: ", df.shape)
print("\nValori lipsa: ", df.isna().sum())

empty_texts = ( df["text"].notna() &
                (df["text"].str.strip() == "") )
print("\nTexte goale: ", empty_texts.sum())

df_clean = df.dropna(
    subset = ["text", "sentiment"]
).copy()

df_clean["text"] = df_clean["text"].str.strip()
df_clean = df_clean[df_clean["text"] != ""]


print("\nRanduri eliminate: ", len(df)-len(df_clean));

os.makedirs("../data/processed", exist_ok=True)
df_clean.to_csv(
    "../data/processed/twitter_training.csv",
    index=False
)

print("\nDuplicate complete:", df_clean.duplicated().sum())
print("Texte duplicate:", df_clean["text"].duplicated().sum())
df_clean = df_clean.drop_duplicates()

text_groups = df_clean.groupby("text")
conflicting_texts = text_groups["sentiment"].nunique()
conflicting_texts = conflicting_texts[conflicting_texts > 1]
print("\nTexte cu etichete de sentiment diferite:",
      len(conflicting_texts))

print("\nDataset curatat")
print("\nDimensiune dupa curatare: ", df_clean.shape)

#suprapuneri trainign-validation
df_validation = pd.read_csv(
    "../data/raw/twitter_validation.csv",
    header=None
)
df_validation.columns = ["id", "entity", "sentiment", "text"]
print("\nDimensiune validation:", df_validation.shape)
df_validation = df_validation.dropna(
    subset=["text", "sentiment"]
).copy()

df_validation["text"] = df_validation["text"].str.strip()
df_validation = df_validation[df_validation["text"] != ""]
overlap_complete = df_validation.merge(
    df_clean,
    on=["id", "entity", "sentiment", "text"],
    how="inner"
)
print("\nInregistrari identice intre training si validation:",
      len(overlap_complete))
overlap_texts = set(df_clean["text"]) & set(df_validation["text"])

print("Texte comune intre training si validation:",
      len(overlap_texts))

#Eliminare texte comune
df_validation_clean = df_validation[
    ~df_validation["text"].isin(df_clean["text"])
].copy()

print("\nDimensiune validation dupa eliminarea suprapunerilor:",
      df_validation_clean.shape)

print("Texte ramase:",
      len(df_validation_clean))

df_validation_clean.to_csv(
    "../data/processed/twitter_validation_clean.csv",
    index=False
)

#Salvare versiune finala
df_clean.to_csv(
    "../data/processed/twitter_training.csv",
    index=False
)

print("\nDistributie training: ")
print(df_clean["sentiment"].value_counts())
print("\nProcente: ")
print((df_clean["sentiment"].value_counts(normalize=True) * 100).round(2))

print("\nDistributie validation: ")
print(df_validation_clean["sentiment"].value_counts())
print("\nProcente: ")
print((df_validation_clean["sentiment"].value_counts(normalize=True) * 100).round(2))

print("\nDataseturile noi au fost salvate")