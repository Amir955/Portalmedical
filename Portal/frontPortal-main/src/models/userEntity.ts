import { NumberFormatStyle } from "@angular/common";
import { Gouvernerats } from "./Gouvernerats";
import { Role } from "./Role";
import { Sexe } from "./Sexe";

export class UserEntity{
    id:number;
    nom:string;
    prenom:string;
    age:Date;
    cin:string;
   email:string;
   password:string;
   role :Role;
   creationDate : Date;
   ville :string;
   codepostal:number;
   gouvernerat:Gouvernerats;
   pays:string;
   sexe:Sexe;
   numtelephone:string ;
   /** Doctors: specialty slug (e.g. "cardiologue"). */
   specialite?: string;
   /** Doctors, public list only: the specialty's label. */
   specialiteLabel?: string;
   /** Doctors' letterhead on printed documents. */
   adresseCabinet?: string;
   codeCnam?: string;
   numeroOrdre?: string;
   /** One title or diploma per line. */
   titres?: string;
   /** Public doctor list only: true when the doctor has a CNAM agreement code. */
   conventionne?: boolean;
  }
