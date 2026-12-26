
package tn.esprit.ville.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "pays")
public class Pays {

    @Id
    private String id;

    private String nom;

    private String codeISO;
}
