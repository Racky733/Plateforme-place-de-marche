package sn.isep.marketplace.modele;
import sn.isep.marketplace.dao.OffreDao;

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
        public void setId(long id){
            this.id = id;        
        }
        public void setPanierId(long panierId){
            this.panierId = panierId;
        }
        public void setOffreId(long offreId){
            this.offreId = offreId;
        }
        public void setQuantite(int quantite){
            this.quantite = quantite;
        }
        public long getId() {
            return id;
        }
        public long getPanierId(){
            return panierId;
        }
        public long getOffreId() {
            return offreId;
        }
        public int getQuantite() {
            return quantite;
        }
}