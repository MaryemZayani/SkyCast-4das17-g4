from django.db import migrations, models


class Migration(migrations.Migration):

    initial = True

    dependencies = []

    operations = [
        migrations.CreateModel(
            name="Rapport",
            fields=[
                ("id", models.BigAutoField(auto_created=True, primary_key=True, serialize=False, verbose_name="ID")),
                ("titre", models.CharField(max_length=150)),
                ("ville_id", models.CharField(blank=True, default="", max_length=64)),
                ("ville", models.CharField(max_length=150)),
                ("station_id", models.BigIntegerField(blank=True, null=True)),
                ("station", models.CharField(max_length=150)),
                ("date_debut", models.DateField()),
                ("date_fin", models.DateField()),
                ("contenu", models.JSONField()),
                ("auteur_id", models.CharField(db_index=True, max_length=64)),
                ("cree_par", models.CharField(max_length=150)),
                ("cree_le", models.DateTimeField(auto_now_add=True)),
            ],
            options={
                "ordering": ["-cree_le"],
            },
        ),
    ]
