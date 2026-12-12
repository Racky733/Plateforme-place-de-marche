package sn.isep.marketplace.modele;

public class LignePanier {
    private long id;
        private long panierId;
        private long offreId;
        private int quantite;
        

        public LignePanier(){
            this.id = id;
            this.panierId = panierId;
            this.offreId = offreId;
            this.quantite = quantite;
            

        }
        public void supprimer(){
        this.offreId = 0;
        this.quantite=0;
    
}
}